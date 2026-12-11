package com.delight.sdk.aiagent.sample.utils

import com.delight.sdk.aiagent.messenger.AIAgentMessenger
import com.delight.sdk.aiagent.sample.model.SampleConversationOptions
import com.delight.sdk.aiagent.sample.model.SampleLauncherOptions

// Called from AgentApplication.onInitSuccess, which the SDK posts to the main thread after init completes.
internal fun applySavedSdkConfig() {
    with(AIAgentMessenger.config) {
        launcher.unreadBadgeEnabled = (PreferenceUtils.launcherOptions ?: SampleLauncherOptions()).unreadBadgeEnabled
        (PreferenceUtils.conversationOptions ?: SampleConversationOptions()).applyTo(conversation)
    }
}
