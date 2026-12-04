package com.sendbird.sdk.aiagent.sample.activities

import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.sendbird.sdk.aiagent.messenger.AIAgentMessenger
import com.sendbird.sdk.aiagent.messenger.interfaces.SessionTokenProvider
import com.sendbird.sdk.aiagent.messenger.model.SessionInfo
import com.sendbird.sdk.aiagent.sample.R
import com.sendbird.sdk.aiagent.sample.consts.Region
import com.sendbird.sdk.aiagent.sample.databinding.SampleLayoutLoginBinding
import com.sendbird.sdk.aiagent.sample.model.ManualUserInfo
import com.sendbird.sdk.aiagent.sample.model.SampleAppInfo
import com.sendbird.sdk.aiagent.sample.model.us3
import com.sendbird.sdk.aiagent.sample.model.userA11y
import com.sendbird.sdk.aiagent.sample.model.userPreprod
import com.sendbird.sdk.aiagent.sample.model.userCoA
import com.sendbird.sdk.aiagent.sample.model.userCoB
import com.sendbird.sdk.aiagent.sample.model.userCoC
import com.sendbird.sdk.aiagent.sample.model.userCoD
import com.sendbird.sdk.aiagent.sample.model.userCoE
import com.sendbird.sdk.aiagent.sample.model.userNo1
import com.sendbird.sdk.aiagent.sample.model.userUs3
import com.sendbird.sdk.aiagent.sample.push.SamplePushService
import com.sendbird.sdk.aiagent.sample.push.unregisterPushToken
import com.sendbird.sdk.aiagent.sample.utils.AbstractSessionHandler
import com.sendbird.sdk.aiagent.sample.utils.PreferenceUtils
import kotlinx.coroutines.launch


class LoginActivity : BaseSampleActivity() {
    override val binding by lazy { SampleLayoutLoginBinding.inflate(layoutInflater) }
    private val appInfo: SampleAppInfo by lazy { PreferenceUtils.sampleAppInfo ?: us3 }
    private val manualUserInfo: ManualUserInfo by lazy { getDefaultAppInfo(appInfo.region) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        with(binding) {
            setContentView(root)
            setDefaultInformation(this@with, manualUserInfo)
            btnSignIn.setOnClickListener {
                val userId = etUserId.text.toString()
                val authToken = etAuthToken.text.toString()
                val context = this@LoginActivity
                // Whoever is signed in now (the anonymous user, at first) holds this device's token, and
                // signing someone else in does not take it off them: it goes first, or the device
                // receives both users' pushes. Unregistering takes a request or two, so a second tap
                // waits.
                btnSignIn.isEnabled = false
                lifecycleScope.launch {
                    // A manual user signed in here registered this device, so a failed unregister asks: going
                    // on would leave their pushes coming to the next user. The anonymous one goes without
                    // asking: they may never have registered here or, with an agent in Copilot mode, cannot
                    // be authenticated to unregister at all, and asking would stop most first sign-ins.
                    val signedInManually = PreferenceUtils.manualUserInfo != null
                    val leaveAnyway = R.string.sample_text_sign_in_anyway.takeIf { signedInManually }
                    if (!unregisterPushToken(appInfo.aiAgentId, leaveAnyway)) {
                        btnSignIn.isEnabled = true
                        return@launch
                    }
                    runCatching {
                        authenticate(userId, authToken)
                    }.onFailure {
                        // The previous user is still the one declared, and unregistering took their token
                        // off: register it for them again.
                        SamplePushService.registerCurrentToken()
                        btnSignIn.isEnabled = true
                        Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun authenticate(userId: String, authToken: String) {
        AIAgentMessenger.updateSessionInfo(SessionInfo.Manual(
            userId = userId,
            sessionToken = authToken,
            sessionHandler = AbstractSessionHandler(),
            sessionTokenProvider = SessionTokenProvider { PreferenceUtils.manualUserInfo?.authToken }
        ))
        PreferenceUtils.manualUserInfo = ManualUserInfo(userId = userId, authToken = authToken)
        // A new user starts with nothing registered, so the device's token is registered for them.
        SamplePushService.registerCurrentToken()
        // The Messenger authenticates the declared session when opening an agent.
        finish()
    }

    private fun setDefaultInformation(binding: SampleLayoutLoginBinding, manualUserInfo: ManualUserInfo) {
        with(binding) {
            with(manualUserInfo) {
                etUserId.setText(userId)
                etAuthToken.setText(authToken)
            }
        }
    }

    private fun getDefaultAppInfo(region: Region): ManualUserInfo {
        return when (region) {
            Region.PRODUCTION -> userUs3
            Region.PREPROD -> userPreprod
            Region.A11Y -> userA11y
            Region.CO_A -> userCoA
            Region.CO_B -> userCoB
            Region.CO_C -> userCoC
            Region.CO_D -> userCoD
            Region.CO_E -> userCoE
            Region.NO1 -> userNo1
        }
    }
}
