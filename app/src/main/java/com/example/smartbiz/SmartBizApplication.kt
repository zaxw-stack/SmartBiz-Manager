package com.example.smartbiz

import android.app.Application
import com.cloudinary.android.MediaManager

class SmartBizApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize Cloudinary
        val config = mapOf(
            "cloud_name" to "dh7fjw6jr",
            "secure" to true
        )
        MediaManager.init(this, config)
    }
}
