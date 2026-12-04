package dev.mousex.android

import android.app.Application
import dev.mousex.android.core.MouseXPrefs
import dev.mousex.android.core.ShizukuManager

class MouseXApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        prefs = MouseXPrefs(this)
        ShizukuManager.init(this)
    }

    companion object {
        lateinit var instance: MouseXApp
            private set

        lateinit var prefs: MouseXPrefs
            private set
    }
}
