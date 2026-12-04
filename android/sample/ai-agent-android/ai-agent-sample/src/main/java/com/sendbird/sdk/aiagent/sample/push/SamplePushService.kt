package com.sendbird.sdk.aiagent.sample.push

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.sendbird.sdk.aiagent.common.utils.Logger
import com.sendbird.sdk.aiagent.messenger.AIAgentMessenger
import com.sendbird.sdk.aiagent.sample.R
import com.sendbird.sdk.aiagent.sample.activities.SplashActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONObject

/**
 * The sample's push receiver. Every token FCM issues goes to the messenger, which registers it for
 * the signed-in user, or holds it for whoever signs in next. Showing a notification is the app's
 * call; the one thing it asks the messenger is whether the message already arrived through the
 * live stream.
 */
class SamplePushService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        Logger.i(">> FCM token issued")
        register(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        // Ids only: the payload carries the message text.
        Logger.i(">> Push received: id=${message.messageId} live=${AIAgentMessenger.isReceivingMessagesLive}")
        // The stream is live, so the message already reached the app. Whether the user saw it is not
        // something the SDK says, and the sample does not track it: it skips the notification either way.
        if (AIAgentMessenger.isReceivingMessagesLive) return

        // The AI Agent payload rides FCM data as one JSON object; anything else is not for this receiver.
        val payload = message.data[PAYLOAD_KEY]?.let { runCatching { JSONObject(it) }.getOrNull() } ?: return
        val body = payload.optString("message").ifBlank { return }
        val title = payload.optJSONObject("sender")?.optString("name")?.ifBlank { null }
        val channelUrl = payload.optJSONObject("channel")?.optString("channel_url")?.ifBlank { null }
        // Keyed by the message, not its text: two pushes that read the same would replace each other.
        val notificationId = (payload.optString("message_id").ifBlank { null } ?: message.messageId ?: body).hashCode()
        showNotification(notificationId, title, body, channelUrl)
    }

    private fun showNotification(notificationId: Int, title: String?, body: String, channelUrl: String?) {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return

        val manager = NotificationManagerCompat.from(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, getString(R.string.app_name), NotificationManager.IMPORTANCE_HIGH),
            )
        }
        // One request code per conversation: with a shared one, FLAG_UPDATE_CURRENT would point every
        // notification at the conversation of the last push.
        val tap = PendingIntent.getActivity(
            this,
            channelUrl.hashCode(),
            SplashActivity.newIntentForConversation(this, channelUrl),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(tap)
            .build()
        manager.notify(notificationId, notification)
    }

    companion object {
        // The data key the AI Agent payload arrives under: {"type","message","sender":{"name"},"channel",...}.
        private const val PAYLOAD_KEY = "sendbird"
        private const val CHANNEL_ID = "sample_push_messages"
        // Outlives the service instance: FCM may destroy it before the registration returns.
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        /**
         * Registers the token FCM currently holds for the signed-in user. Called at every start and
         * at sign-in: [onNewToken] fires only when FCM issues a new token, so a token issued earlier,
         * or a user who signs in later, would otherwise go without one.
         */
        fun registerCurrentToken() {
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { register(it) }
                .addOnFailureListener { Logger.w(">> No FCM token: $it") }
        }

        /**
         * Unregisters the token FCM currently holds for the signed-in user, and says whether it did.
         * The SDK does not retry, and the request needs this user's session: a caller that signs out
         * or switches users after a false gives up the only chance to stop this user's pushes, so
         * whether to go on is its call.
         *
         * A session restored from an earlier run but not yet authenticated in this one is
         * authenticated against [aiAgentId] first, since the request needs it signed in.
         */
        suspend fun unregisterCurrentToken(aiAgentId: String): Boolean {
            val token = runCatching { FirebaseMessaging.getInstance().token.await() }
                .onFailure { if (it is CancellationException) throw it }
                .getOrNull()
            if (token == null) {
                Logger.w(">> No FCM token to unregister")
                return false
            }
            return runCatching {
                if (AIAgentMessenger.currentUser == null) AIAgentMessenger.authenticate(aiAgentId)
                AIAgentMessenger.unregisterPushToken(token)
            }
                // A cancelled caller stays cancelled: its activity may be gone, so no dialog may follow.
                .onFailure { if (it is CancellationException) throw it }
                .onSuccess { Logger.i(">> Push token unregistered") }
                .onFailure { Logger.w(">> Push token unregister failed: $it") }
                .isSuccess
        }

        private fun register(token: String) {
            scope.launch {
                runCatching { AIAgentMessenger.registerPushToken(token) }
                    .onFailure { if (it is CancellationException) throw it }
                    .onSuccess { Logger.i(">> Push token registered") }
                    .onFailure { Logger.w(">> Push token registration failed: $it") }
            }
        }
    }
}
