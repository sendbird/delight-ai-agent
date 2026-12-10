package com.sendbird.sdk.aiagent.sample.activities

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.sendbird.sdk.aiagent.sample.R
import com.sendbird.sdk.aiagent.sample.consts.Region
import com.sendbird.sdk.aiagent.sample.databinding.SampleLayoutSelectAppInfoBinding
import com.sendbird.sdk.aiagent.sample.model.SampleAppInfo
import com.sendbird.sdk.aiagent.sample.model.SampleContextOptions
import com.sendbird.sdk.aiagent.sample.model.SampleConversationOptions
import com.sendbird.sdk.aiagent.sample.model.SampleLauncherOptions
import com.sendbird.sdk.aiagent.sample.model.preprod
import com.sendbird.sdk.aiagent.sample.model.a11y
import com.sendbird.sdk.aiagent.sample.model.coA
import com.sendbird.sdk.aiagent.sample.model.coB
import com.sendbird.sdk.aiagent.sample.model.coC
import com.sendbird.sdk.aiagent.sample.model.coD
import com.sendbird.sdk.aiagent.sample.model.coE
import com.sendbird.sdk.aiagent.sample.model.us3
import com.sendbird.sdk.aiagent.sample.utils.PreferenceUtils
import com.sendbird.sdk.aiagent.sample.utils.apiHost
import com.sendbird.sdk.aiagent.sample.utils.awaitInitializeMessenger
import com.sendbird.sdk.aiagent.sample.utils.toRegion
import com.sendbird.sdk.aiagent.sample.utils.wsHost
import com.sendbird.sdk.aiagent.sample.views.AppInfoSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SelectAppInfoActivity : BaseSampleActivity() {
    private lateinit var appInfo: SampleAppInfo
    override val binding by lazy { SampleLayoutSelectAppInfoBinding.inflate(layoutInflater) }
    private val settings by lazy { AppInfoSettings(binding) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        with(binding) {
            setContentView(root)
            val spinnerItems = resources.getStringArray(R.array.sb_regions)
            val myAdapter = ArrayAdapter(this@SelectAppInfoActivity, R.layout.spinner_dropdown_item_dark, spinnerItems).apply {
                setDropDownViewResource(R.layout.spinner_dropdown_item_dark)
            }
            sRegion.adapter = myAdapter
            sRegion.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                    (view as? TextView)?.setTextColor(ContextCompat.getColor(this@SelectAppInfoActivity, R.color.white))
                    appInfo = getDefaultAppInfo(spinnerItems[position].toRegion(this@SelectAppInfoActivity))
                    setDefaultInformation(this@with, appInfo)
                }

                override fun onNothingSelected(parent: AdapterView<*>) {}
            }
            settings.initialize(
                savedInstanceState,
                PreferenceUtils.launcherOptions ?: SampleLauncherOptions(),
                PreferenceUtils.conversationOptions ?: SampleConversationOptions(),
                PreferenceUtils.contextOptions ?: SampleContextOptions(),
            )

            btnSave.setOnClickListener {
                // A second tap before this screen finishes would open the main screen twice.
                btnSave.isEnabled = false
                val launcherOptions = settings.readLauncherOptions()
                val conversationOptions = settings.readConversationOptions()
                val contextOptions = settings.readContextOptions()
                val aiAgentId = etAIAgentId.text.toString()
                val appId = etAppId.text.toString()
                val context = this@SelectAppInfoActivity
                val apiHost = appInfo.region.apiHost() ?: "https://api-$appId.app.delight.ai"
                val wsHost = appInfo.region.wsHost() ?: "wss://ws-$appId.app.delight.ai"

                lifecycleScope.launch(Dispatchers.Default) {
                    runCatching {
                        // Saved before init because AgentApplication.onInitSuccess applies them to the SDK.
                        PreferenceUtils.launcherOptions = launcherOptions
                        PreferenceUtils.conversationOptions = conversationOptions
                        PreferenceUtils.contextOptions = contextOptions
                        context.awaitInitializeMessenger(appId, apiHost, wsHost)

                        // save local storage
                        PreferenceUtils.sampleAppInfo = appInfo.copy(
                            aiAgentId = aiAgentId,
                            appId = appId
                        )
                        withContext(Dispatchers.Main) {
                            startActivity(ViewMainActivity.newIntent(this@SelectAppInfoActivity, aiAgentId))
                            finish()
                        }
                    }.onFailure {
                        withContext(Dispatchers.Main) {
                            btnSave.isEnabled = true
                            Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        settings.saveInstanceState(outState)
    }

    private fun setDefaultInformation(binding: SampleLayoutSelectAppInfoBinding, appInfo: SampleAppInfo) {
        with(binding) {
            with(appInfo) {
                etAppId.setText(appId)
                etAIAgentId.setText(aiAgentId)
            }
        }
    }

    private fun getDefaultAppInfo(region: Region): SampleAppInfo {
        return when (region) {
            Region.PRODUCTION -> us3
            Region.PREPROD -> preprod
            Region.A11Y -> a11y
            Region.CO_A -> coA
            Region.CO_B -> coB
            Region.CO_C -> coC
            Region.CO_D -> coD
            Region.CO_E -> coE
        }
    }
}
