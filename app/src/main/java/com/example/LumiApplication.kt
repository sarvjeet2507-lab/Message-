package com.example

import android.app.Application
import com.example.core.AppContainer
import com.example.sms.NotificationHelper

class LumiApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannels(this)
    }
}
