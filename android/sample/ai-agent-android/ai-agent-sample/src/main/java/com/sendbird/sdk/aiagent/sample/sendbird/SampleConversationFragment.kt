package com.sendbird.sdk.aiagent.sample.sendbird

import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.sendbird.sdk.aiagent.exception.AIAgentException
import com.sendbird.sdk.aiagent.messenger.channel.model.ConversationStatus
import com.sendbird.sdk.aiagent.messenger.modules.components.ConversationHeaderComponent
import com.sendbird.sdk.aiagent.messenger.ui.fragment.ConversationFragment
import com.sendbird.sdk.aiagent.sample.R
import kotlinx.coroutines.launch

internal class SampleConversationFragment : ConversationFragment() {

    override fun registerHeaderComponentEvents(headerComponent: ConversationHeaderComponent) {
        super.registerHeaderComponentEvents(headerComponent)
        // A hidden gesture instead of a button so screenshot tests see the stock header.
        headerComponent.headerView.setOnLongClickListener {
            if (viewModel.channel?.conversation?.status != ConversationStatus.OPEN) return@setOnLongClickListener false
            showForceCloseDialog()
            true
        }
    }

    private fun showForceCloseDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.sample_text_force_close_title)
            .setMessage(R.string.sample_text_force_close_message)
            .setPositiveButton(R.string.sample_text_force_close_confirm) { _, _ -> forceCloseConversation() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun forceCloseConversation() {
        lifecycleScope.launch {
            try {
                viewModel.closeConversation()
            } catch (e: AIAgentException) {
                val context = view?.context ?: return@launch
                Toast.makeText(context, getString(R.string.sample_text_force_close_failed, e.message), Toast.LENGTH_SHORT).show()
            }
        }
    }
}
