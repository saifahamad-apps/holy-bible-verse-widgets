package com.holybibleversewidgets.app

import android.app.Application
import android.content.Context
import com.holybibleversewidgets.app.crash.CrashCatcher
import com.holybibleversewidgets.app.data.AppPreferences

class HolyBibleApp : Application() {

    val preferences: AppPreferences by lazy { AppPreferences(this) }

    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)
        // EARLIEST: attachBaseContext runs before ANY content provider is
        // installed, so this removes the provider-ordering question
        // entirely — the handler is in place before androidx.startup (or
        // anything else) can crash. The fixed2 build proved the provider
        // alone was not enough: its handler never fired even though
        // CrashCatcherProvider is first in the manifest. CrashCatcher.install
        // is idempotent, so the provider and onCreate installs below are
        // harmless repeats. This must never throw.
        try {
            CrashCatcher.install(this)
        } catch (_: Throwable) {
        }
    }

    override fun onCreate() {
        super.onCreate()
        // FIRST: install the global crash catcher, before anything else runs,
        // so a launch crash is captured to a file + shown on screen instead of
        // silently closing the app (v1.0.10 still crashed with no visible cause).
        CrashCatcher.install(this)
        // Intentionally lightweight: no blocking I/O or heavy SDK init here so the first frame
        // renders immediately without ever showing a black screen.
    }
}
