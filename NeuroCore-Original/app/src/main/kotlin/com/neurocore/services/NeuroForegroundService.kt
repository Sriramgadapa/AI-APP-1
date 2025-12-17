package com.neurocore.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.neurocore.R
import timber.log.Timber

/**
 * NeuroForegroundService: Keeps NeuroCore alive in memory
 * Prevents the system from killing background threads
 */
class NeuroForegroundService : Service() {

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "neurocore_channel"
    }

    override fun onCreate() {
        super.onCreate()
        Timber.d("NeuroForegroundService created")
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Timber.d("NeuroForegroundService started")

        // Create and show persistent notification
        val notification = createNotification()
        startForeground(NOTIFICATION_ID, notification)

        // Return STICKY to restart if killed
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "NeuroCore Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "NeuroCore Automation Suite"
                setShowBadge(false)
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("NeuroCore Active")
            .setContentText("Automation suite running...")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        Timber.d("NeuroForegroundService destroyed")
    }
}
