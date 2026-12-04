package com.sendbird.sdk.aiagent.sample.push

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.InsetDrawable
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import com.sendbird.sdk.aiagent.sample.R
import com.sendbird.sdk.aiagent.sample.databinding.SampleDialogConfirmBinding
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Takes this device's token off the signed-in user before they leave, and clears the notifications
 * they got here. Returns whether to go on leaving. When unregistering fails and [leaveAnyway] is
 * given, a dialog asks whether to leave anyway, on a button with that label; without it, leaving goes on.
 */
suspend fun AppCompatActivity.unregisterPushToken(aiAgentId: String, @StringRes leaveAnyway: Int?): Boolean {
    val leave = SamplePushService.unregisterCurrentToken(aiAgentId) ||
        leaveAnyway == null ||
        confirmLeaveAnyway(leaveAnyway)
    if (leave) NotificationManagerCompat.from(this).cancelAll()
    return leave
}

private suspend fun AppCompatActivity.confirmLeaveAnyway(@StringRes leaveAnyway: Int): Boolean =
    suspendCancellableCoroutine { continuation ->
        val binding = SampleDialogConfirmBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this).setView(binding.root).create()
        var confirmed = false
        binding.tvMessage.setText(R.string.sample_text_push_unregister_failed)
        binding.btnConfirm.setText(leaveAnyway)
        binding.btnConfirm.setOnClickListener {
            confirmed = true
            dialog.dismiss()
        }
        binding.btnCancel.setOnClickListener { dialog.dismiss() }
        // Every way out (buttons, back, outside tap, cancellation) ends here, so it resumes once.
        dialog.setOnDismissListener { continuation.resume(confirmed) }
        val inset = (24 * resources.displayMetrics.density).toInt()
        dialog.window?.setBackgroundDrawable(InsetDrawable(ColorDrawable(Color.TRANSPARENT), inset))
        dialog.show()
        continuation.invokeOnCancellation { dialog.dismiss() }
    }
