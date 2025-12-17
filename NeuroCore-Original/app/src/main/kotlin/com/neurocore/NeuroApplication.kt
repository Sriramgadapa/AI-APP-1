package com.neurocore

import android.app.Application
import android.os.Build
import timber.log.Timber

/**
 * NeuroCore Application class - Entry point for app initialization
 */
class NeuroApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize logging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        Timber.d("NeuroCore Application started")
        Timber.d("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
        Timber.d("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
    }
}
