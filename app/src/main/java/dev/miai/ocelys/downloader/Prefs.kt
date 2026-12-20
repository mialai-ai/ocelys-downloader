// Attention : Code généré par IA
package dev.miai.ocelys.downloader

import android.content.Context

/** Réglages locaux. Le bridge est désactivé par défaut (opt-in explicite). */
object Prefs {
    private const val NAME = "ocelys_downloader"
    private const val KEY_BRIDGE_ENABLED = "bridge_enabled"
    private const val KEY_OLED_BLACK = "oled_black"

    fun bridgeEnabled(context: Context): Boolean =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_BRIDGE_ENABLED, false)

    fun setBridgeEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_BRIDGE_ENABLED, enabled).apply()
    }

    fun oledBlack(context: Context): Boolean =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_OLED_BLACK, false)

    fun setOledBlack(context: Context, enabled: Boolean) {
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_OLED_BLACK, enabled).apply()
    }
}
