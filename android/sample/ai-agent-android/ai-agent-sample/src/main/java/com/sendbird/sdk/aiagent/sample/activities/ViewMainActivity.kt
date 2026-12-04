package com.sendbird.sdk.aiagent.sample.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.sendbird.sdk.aiagent.common.extensions.addRipple
import com.sendbird.sdk.aiagent.common.extensions.aiAgentId
import com.sendbird.sdk.aiagent.messenger.AIAgentMessenger
import com.sendbird.sdk.aiagent.messenger.BuildConfig
import com.sendbird.sdk.aiagent.messenger.ui.MessengerLauncher
import com.sendbird.sdk.aiagent.messenger.ui.activity.MessengerActivity
import com.sendbird.sdk.aiagent.sample.R
import com.sendbird.sdk.aiagent.sample.databinding.ActivityViewMainBinding
import com.sendbird.sdk.aiagent.sample.model.SampleContextOptions
import com.sendbird.sdk.aiagent.sample.model.SampleLauncherOptions
import com.sendbird.sdk.aiagent.sample.model.us3
import com.sendbird.sdk.aiagent.sample.push.unregisterPushToken
import com.sendbird.sdk.aiagent.sample.utils.PreferenceUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ViewMainActivity : BaseSampleActivity() {
    override val binding: ActivityViewMainBinding by lazy { ActivityViewMainBinding.inflate(layoutInflater) }

    private val aiAgentId: String? by lazy { intent.extras.aiAgentId }
    private val contextOptions: SampleContextOptions by lazy { PreferenceUtils.contextOptions ?: SampleContextOptions() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        initMessengerLauncher()
        setButtonForFullScreenAiAgent()
        initManualUserProfile()
        initView()
    }

    override fun onResume() {
        super.onResume()
        drawFingerPrint()
    }

    private fun initManualUserProfile() {
        with(binding.ivProfile) {
            setOnClickListener {
                startActivity(Intent(this@ViewMainActivity, LoginActivity::class.java))
            }
            addRipple()
        }
    }

    private fun initMessengerLauncher() {
        aiAgentId?.let {
            val params = (PreferenceUtils.launcherOptions ?: SampleLauncherOptions()).toLayoutParams()
            MessengerLauncher(this, it, contextOptions.toLauncherSettingsParams(params)).attach()
        } ?: run {
            Toast.makeText(this, R.string.aa_text_error_not_found_aiagent_id, Toast.LENGTH_SHORT).show()
            finishAffinity()
        }
    }

    private fun setButtonForFullScreenAiAgent() {
        binding.btnViewDemo.setOnClickListener {
            aiAgentId?.let {
                startActivity(
                    MessengerActivity.newIntentForConversation(
                        this,
                        it,
                        conversationSettingsParams = contextOptions.toConversationSettingsParams(),
                    )
                )
            }
        }
    }

    private fun initView() {
        binding.btnLogout.setOnClickListener {
            // Unregistering takes a request or two: a second tap would log out twice.
            it.isEnabled = false
            logout()
        }
    }

    private fun logout() {
        val aiAgentId = aiAgentId ?: return
        // Before deauthenticate and before the saved user is cleared: the request needs this user's
        // session, and this device must stop receiving this user's pushes.
        lifecycleScope.launch {
            if (unregisterPushToken(aiAgentId, R.string.sample_text_logout_anyway)) {
                finishLogout()
            } else {
                binding.btnLogout.isEnabled = true
            }
        }
    }

    private suspend fun finishLogout() {
        withContext(Dispatchers.IO) {
            PreferenceUtils.clearAll()
            AIAgentMessenger.deauthenticate()
        }
        finishAffinity()
        startActivity(Intent(this@ViewMainActivity, SelectAppInfoActivity::class.java))
    }

    private fun drawFingerPrint() {
        lifecycleScope.launch {
            val fingerPrint = withContext(Dispatchers.IO) {
                val region = (PreferenceUtils.sampleAppInfo ?: us3).region.name
                val fingerPrint = "${BuildConfig.VERSION_NAME} - [$region]"

                PreferenceUtils.manualUserInfo?.let {
                    "${fingerPrint}\t\t${it.userId}"
                } ?: fingerPrint
            }

            withContext(Dispatchers.Main) {
                binding.tvInformation.text = fingerPrint
            }
        }
    }

    companion object {
        private const val KEY_AI_AGENT_ID = "KEY_AI_AGENT_ID"
        internal fun newIntent(context: Context, aiAgentId: String): Intent {
            return Intent(context, ViewMainActivity::class.java).apply {
                putExtra(KEY_AI_AGENT_ID, aiAgentId)
            }
        }
    }
}
