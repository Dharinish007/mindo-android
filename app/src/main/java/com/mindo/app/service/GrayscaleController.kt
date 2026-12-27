package com.mindo.app.service

import android.content.Context
import android.provider.Settings

/**
 * Manages True System Grayscale (monochrome daltonizer) ONLY inside tracked apps
 * after Break 1. Safely tracks whether Mindo turned grayscale on so it never
 * turns off a user's own manual grayscale setting.
 */
class GrayscaleController(private val context: Context) {

    private var mindoEnabledGrayscale = false
    private var previousDaltonizerEnabled = 0
    private var previousDaltonizerMode = -1

    fun canUseTrueGrayscale(): Boolean = PermissionHelper.hasWriteSecureSettings(context)

    fun setSystemGrayscale(enable: Boolean): Boolean {
        if (!canUseTrueGrayscale()) return false
        val resolver = context.contentResolver

        return runCatching {
            if (enable) {
                if (!mindoEnabledGrayscale) {
                    previousDaltonizerEnabled = Settings.Secure.getInt(
                        resolver,
                        DALTONIZER_ENABLED,
                        0,
                    )
                    previousDaltonizerMode = Settings.Secure.getInt(
                        resolver,
                        DALTONIZER_MODE,
                        -1,
                    )
                    Settings.Secure.putInt(resolver, DALTONIZER_MODE, MODE_MONOCHROME)
                    Settings.Secure.putInt(resolver, DALTONIZER_ENABLED, 1)
                    mindoEnabledGrayscale = true
                }
            } else {
                restoreIfNeeded()
            }
            true
        }.getOrDefault(false)
    }

    fun restoreIfNeeded() {
        if (!mindoEnabledGrayscale || !canUseTrueGrayscale()) {
            mindoEnabledGrayscale = false
            return
        }
        val resolver = context.contentResolver
        runCatching {
            Settings.Secure.putInt(resolver, DALTONIZER_ENABLED, previousDaltonizerEnabled)
            if (previousDaltonizerMode >= 0) {
                Settings.Secure.putInt(resolver, DALTONIZER_MODE, previousDaltonizerMode)
            }
        }
        mindoEnabledGrayscale = false
    }

    companion object {
        private const val DALTONIZER_ENABLED = "accessibility_display_daltonizer_enabled"
        private const val DALTONIZER_MODE = "accessibility_display_daltonizer"
        private const val MODE_MONOCHROME = 0
    }
}
