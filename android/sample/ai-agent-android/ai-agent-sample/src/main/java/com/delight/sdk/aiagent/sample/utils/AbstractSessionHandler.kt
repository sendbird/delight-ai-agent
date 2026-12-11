package com.delight.sdk.aiagent.sample.utils

import com.delight.sdk.aiagent.messenger.interfaces.AIAgentSessionHandler
import com.delight.sdk.aiagent.common.utils.Logger

class AbstractSessionHandler : AIAgentSessionHandler() {
    override fun onSessionClosed() {
        Logger.w("Session closed")
    }
}
