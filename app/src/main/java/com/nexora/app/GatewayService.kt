
package com.nexora.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder

class GatewayService : Service() {

    companion object {
        const val ACTION_START =
            "com.nexora.app.action.START_GATEWAY"

        const val ACTION_STOP =
            "com.nexora.app.action.STOP_GATEWAY"

        const val ACTION_STATUS =
            "com.nexora.app.action.GATEWAY_STATUS"

        const val EXTRA_RUNNING = "gateway_running"

        private const val CHANNEL_ID = "nexora_gateway"
        private const val NOTIFICATION_ID = 1001

        @Volatile
        var isRunning: Boolean = false
            private set

        fun start(context: Context) {
            val intent = Intent(
                context,
                GatewayService::class.java
            ).apply {
                action = ACTION_START
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(
                context,
                GatewayService::class.java
            ).apply {
                action = ACTION_STOP
            }

            context.startService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_START -> {
                startForeground(
                    NOTIFICATION_ID,
                    createNotification("Gateway is starting")
                )

                isRunning = true

                DataUsageTracker.takeBaseline(this)

                updateNotification("Gateway is ready for integration")
            }

            ACTION_STOP -> {
                isRunning = false

                DataUsageTracker.resetBaseline(this)

                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }

            else -> {
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Nexora Gateway",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager = getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(
        message: String
    ): Notification {

        val builder =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(this, CHANNEL_ID)
            } else {
                Notification.Builder(this)
            }

        return builder
            .setContentTitle("Nexora Gateway")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(message: String) {
        val manager = getSystemService(
            NotificationManager::class.java
        )

        manager.notify(
            NOTIFICATION_ID,
            createNotification(message)
        )
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        isRunning = false
        super.onDestroy()
    }
}
