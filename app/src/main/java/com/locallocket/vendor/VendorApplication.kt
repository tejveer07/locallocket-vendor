package com.locallocket.vendor

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class VendorApplication : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
