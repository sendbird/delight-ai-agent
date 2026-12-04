package com.sendbird.sdk.aiagent.sample

import android.app.Application
import android.content.res.Configuration
import com.sendbird.sdk.aiagent.exception.AIAgentException
import com.sendbird.sdk.aiagent.common.utils.LoggerLevel
import com.sendbird.sdk.aiagent.messenger.AIAgentMessenger
import com.sendbird.sdk.aiagent.messenger.consts.MessengerThemeMode
import com.sendbird.sdk.aiagent.messenger.interfaces.MessengerInitResultHandler
import com.sendbird.sdk.aiagent.messenger.interfaces.SessionTokenProvider
import com.sendbird.sdk.aiagent.messenger.model.MessengerInitParams
import com.sendbird.sdk.aiagent.messenger.model.SessionInfo
import com.sendbird.sdk.aiagent.messenger.providers.AIAgentAdapterProviders
import com.sendbird.sdk.aiagent.messenger.providers.AIAgentFragmentProviders
import com.sendbird.sdk.aiagent.messenger.providers.ConversationFragmentProvider
import com.sendbird.sdk.aiagent.messenger.providers.ConversationListAdapterProvider
import com.sendbird.sdk.aiagent.sample.consts.InitState
import com.sendbird.sdk.aiagent.sample.model.SampleAppInfo
import com.sendbird.sdk.aiagent.sample.model.us3
import com.sendbird.sdk.aiagent.sample.push.SamplePushService
import com.sendbird.sdk.aiagent.sample.sendbird.CustomConversationListAdapter
import com.sendbird.sdk.aiagent.sample.sendbird.SampleConversationFragment
import com.sendbird.sdk.aiagent.sample.utils.AbstractSessionHandler
import com.sendbird.sdk.aiagent.sample.utils.PreferenceUtils
import com.sendbird.sdk.aiagent.sample.utils.apiHost
import com.sendbird.sdk.aiagent.sample.utils.applySavedSdkConfig
import com.sendbird.sdk.aiagent.sample.utils.getCurrentTheme
import kotlinx.coroutines.flow.MutableStateFlow

class AgentApplication : Application(), MessengerInitResultHandler {
    override fun onCreate() {
        super.onCreate()
        initHandler = this

        PreferenceUtils.init(applicationContext)
        val appInfo: SampleAppInfo = PreferenceUtils.sampleAppInfo ?: us3
        AIAgentMessenger.initialize(MessengerInitParams(
            context = applicationContext,
            appId = appInfo.appId,
            theme = applicationContext.getCurrentTheme(),
            initResultHandler = this,
            apiHost = appInfo.region.apiHost(),
            loggerLevel = LoggerLevel.VERBOSE
        ))
        registerProviders()
    }

    // Here rather than in an activity: a process restored onto MessengerActivity never creates ViewMainActivity.
    private fun registerProviders() {
        AIAgentAdapterProviders.conversationList =
            ConversationListAdapterProvider { uiParams, onItemClickListener ->
                CustomConversationListAdapter(uiParams, onItemClickListener)
            }
        AIAgentFragmentProviders.conversation = ConversationFragmentProvider { _, args ->
            SampleConversationFragment().apply { arguments = args }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)

        if (newConfig.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES) {
            AIAgentMessenger.setThemeMode(MessengerThemeMode.Dark)
        } else if (newConfig.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_NO) {
            AIAgentMessenger.setThemeMode(MessengerThemeMode.Light)
        }
    }

    override fun onInitSuccess() {
        val sessionInfo = PreferenceUtils.manualUserInfo?.let {
            SessionInfo.Manual(
                userId = it.userId,
                sessionToken = it.authToken,
                sessionHandler = AbstractSessionHandler(),
                sessionTokenProvider = SessionTokenProvider {
                    // Real apps fetch a fresh token from their auth server here; returning null ends the session.
                    PreferenceUtils.manualUserInfo?.authToken
                }
            )
        } ?: run {
            SessionInfo.Anonymous()
        }
        AIAgentMessenger.updateSessionInfo(sessionInfo)
        // A token FCM issued before this run never reaches onNewToken again, so every start registers it.
        SamplePushService.registerCurrentToken()
        applySavedSdkConfig()
        initState.value = InitState.SUCCEED
    }

    override fun onInitFailure(e: AIAgentException) {
        initState.value = InitState.FAILED
    }

    override fun onMigrationStarted() {
        initState.value = InitState.MIGRATING
    }

    companion object {
        internal val initState = MutableStateFlow(InitState.NONE)
        internal var initHandler: MessengerInitResultHandler? = null
    }
}
