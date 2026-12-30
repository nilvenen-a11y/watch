package com.example.callwake.phone

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.app.Notification
import android.util.Log
import com.google.android.gms.wearable.Wearable

/**
 * Reads call-category notifications from the phone's dialer and forwards a
 * compact payload to connected Wear OS nodes. Android requires the user to
 * explicitly enable Notification access for this service.
 */
class CallNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val n = sbn.notification ?: return
        if (n.category != Notification.CATEGORY_CALL) return

        val extras = n.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()
            ?: "Входящий звонок"
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()

        val payload = "$title\n$text".toByteArray(Charsets.UTF_8)
        Wearable.getNodeClient(this).connectedNodes
            .addOnSuccessListener { nodes ->
                nodes.forEach { node ->
                    Wearable.getMessageClient(this)
                        .sendMessage(node.id, "/callwake/incoming", payload)
                }
            }
            .addOnFailureListener { Log.w("CallWake", "Не удалось найти часы", it) }
    }
}
