package com.zeller.terminalapp.di

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * A custom Application class responsible for initializing Koin when the app starts.
 */
class KoinApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            // Provides the Android application context to Koin
            androidContext(this@KoinApp)
            // Declare all the modules that Koin needs to manage
            modules(appComponent)
        }
    }
}
