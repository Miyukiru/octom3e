package io.github.miyukiru.octonya.debug

import android.app.Application

class OctoNyaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DebugLog.init(this)
        DebugLog.d("Application.onCreate")
    }
}
