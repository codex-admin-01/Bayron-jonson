package com.example.data

import android.content.Context
import com.example.ui.AppLanguage

class SettingsManager(context: Context) {
    private val prefs = context.getSharedPreferences("hisabkitab_settings", Context.MODE_PRIVATE)

    fun getLanguage(): AppLanguage {
        val code = prefs.getString("app_lang", "en") ?: "en"
        return if (code == "bn") AppLanguage.BANGLA else AppLanguage.ENGLISH
    }

    fun setLanguage(lang: AppLanguage) {
        prefs.edit().putString("app_lang", lang.code).apply()
    }

    fun getCurrency(): String {
        return prefs.getString("currency", "৳") ?: "৳"
    }

    fun setCurrency(symbol: String) {
        prefs.edit().putString("currency", symbol).apply()
    }

    fun isDarkModeEnabled(): Boolean {
        // Default to true because it is a minimalist dark fintech themed app
        return prefs.getBoolean("dark_mode", true)
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
    }

    fun getPin(): String {
        return prefs.getString("app_pin", "") ?: ""
    }

    fun setPin(pin: String) {
        prefs.edit().putString("app_pin", pin).apply()
    }

    fun getBudgetLimit(): Double {
        return prefs.getFloat("budget_limit", 0f).toDouble()
    }

    fun setBudgetLimit(limit: Double) {
        prefs.edit().putFloat("budget_limit", limit.toFloat()).apply()
    }

    fun isBiometricsEnabled(): Boolean {
        return prefs.getBoolean("biometrics_enabled", false)
    }

    fun setBiometricsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("biometrics_enabled", enabled).apply()
    }
}

