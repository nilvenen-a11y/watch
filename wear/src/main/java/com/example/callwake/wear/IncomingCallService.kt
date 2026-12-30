package com.example.callwake.wear

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class IncomingCallService : WearableListenerService() {
    override fun onMessageReceived(event: MessageEvent) {
        if (event.path != "/callwake/incoming") return
        val parts = String(event.data, Charsets.UTF_8).split("\n", limit = 2)
        val caller = parts.getOrNull(0)?.ifBlank { "Входящий звонок" } ?: "Входящий звонок"
        val detail = parts.getOrNull(1).orEmpty()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "incoming_calls"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "Входящие звонки", NotificationManager.IMPORTANCE_HIGH)
                    .apply { description = "Уведомления о входящих звонках с телефона" }
            )
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.sym_call_incoming)
            .setContentTitle(caller)
            .setContentText(detail.ifBlank { "Входящий звонок" })
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(this).notify(7001, notification)
        } catch (_: SecurityException) {
            // On Wear OS 4/5, grant notification permission in system settings.
        }
    }
}
