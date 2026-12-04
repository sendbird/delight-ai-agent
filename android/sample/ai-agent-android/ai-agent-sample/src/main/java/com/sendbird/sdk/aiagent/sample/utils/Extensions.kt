package com.sendbird.sdk.aiagent.sample.utils

import android.content.Context
import android.content.res.Configuration
import com.sendbird.sdk.aiagent.exception.AIAgentException
import com.sendbird.sdk.aiagent.common.utils.LoggerLevel
import com.sendbird.sdk.aiagent.messenger.AIAgentMessenger
import com.sendbird.sdk.aiagent.messenger.consts.MessengerThemeMode
import com.sendbird.sdk.aiagent.messenger.interfaces.MessengerInitResultHandler
import com.sendbird.sdk.aiagent.messenger.model.MessengerInitParams
import com.sendbird.sdk.aiagent.messenger.model.SessionInfo
import com.sendbird.sdk.aiagent.sample.AgentApplication
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

fun Context.isDarkTheme(): Boolean {
    val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    return currentNightMode == Configuration.UI_MODE_NIGHT_YES
}

fun Context.getCurrentTheme(): MessengerThemeMode {
    return if (applicationContext.isDarkTheme()) {
        MessengerThemeMode.Dark
    } else {
        MessengerThemeMode.Light
    }
}

suspend fun Context.initializeMessenger(
    appId: String,
    apiHost: String?,
) = suspendCoroutine { cont ->
    AIAgentMessenger.initialize(
        MessengerInitParams(
            context = this,
            appId = appId,
            theme = getCurrentTheme(),
            initResultHandler = object : MessengerInitResultHandler {
                override fun onInitSuccess() {
                    AgentApplication.initHandler?.onInitSuccess()
                    cont.resume(Unit)
                }

                override fun onInitFailure(e: AIAgentException) {
                    AgentApplication.initHandler?.onInitFailure(e)
                    cont.resumeWithException(e)
                }
                override fun onMigrationStarted() {
                    AgentApplication.initHandler?.onMigrationStarted()
                }
            },
            apiHost = apiHost,
            loggerLevel = LoggerLevel.VERBOSE
        )
    )
}
