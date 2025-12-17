package com.neurocore.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.neurocore.services.NeuroForegroundService
import timber.log.Timber

/**
 * BootCompletedReceiver: Starts NeuroCore when device boots
 */
class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Timber.d("Boot completed, starting NeuroCore")
            val serviceIntent = Intent(context, NeuroForegroundService::class.java)
            context.startForegroundService(serviceIntent)
        }
    }
}
