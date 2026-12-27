package com.burpdroid.core.network.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProxyForegroundService : Service() {

    companion object {
        const val ACTION_START = "com.burpdroid.app.action.START_PROXY"
        const val ACTION_STOP = "com.burpdroid.app.action.STOP_PROXY"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ProxyNotificationHelper.createChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                startForeground(
                    ProxyNotificationHelper.NOTIFICATION_ID,
                    ProxyNotificationHelper.buildNotification(this)
                )
            }
            ACTION_STOP -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }
}
