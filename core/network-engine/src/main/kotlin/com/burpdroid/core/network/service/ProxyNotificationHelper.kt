package com.burpdroid.core.network.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build

object ProxyNotificationHelper {
    const val CHANNEL_ID = "burpdroid_proxy"
    const val CHANNEL_NAME = "BurpDroid Proxy"
    const val NOTIFICATION_ID = 1001

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Proxy status notifications"
                setShowBadge(false)
            }
            val nm = context.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    fun buildNotification(context: Context): Notification {
        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
        val pi = if (launchIntent != null) {
            PendingIntent.getActivity(
                context, 0, launchIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
        } else null

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }

        return builder
            .setContentTitle("BurpDroid Proxy")
            .setContentText("Proxy is running")
            .setSmallIcon(android.R.drawable.ic_menu_manage)
            .apply { if (pi != null) setContentIntent(pi) }
            .setOngoing(true)
            .build()
    }
}
