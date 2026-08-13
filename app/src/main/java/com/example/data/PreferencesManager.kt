package com.example.data

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("climate_prefs", Context.MODE_PRIVATE)

    var isOnboardingCompleted: Boolean
        get() = prefs.getBoolean("is_onboarding_completed", false)
        set(value) = prefs.edit().putBoolean("is_onboarding_completed", value).apply()

    var isDarkMode: Boolean
        get() = prefs.getBoolean("is_dark_mode", false)
        set(value) = prefs.edit().putBoolean("is_dark_mode", value).apply()

    var selectedCountry: String
        get() = prefs.getString("selected_country", "Global") ?: "Global"
        set(value) = prefs.edit().putString("selected_country", value).apply()

    var notifyDailyFact: Boolean
        get() = prefs.getBoolean("notify_daily_fact", true)
        set(value) = prefs.edit().putBoolean("notify_daily_fact", value).apply()

    var notifyDailyTip: Boolean
        get() = prefs.getBoolean("notify_daily_tip", true)
        set(value) = prefs.edit().putBoolean("notify_daily_tip", value).apply()

    var autoRefreshWeather: Boolean
        get() = prefs.getBoolean("auto_refresh_weather", true)
        set(value) = prefs.edit().putBoolean("auto_refresh_weather", value).apply()

    var isAdminUnlocked: Boolean
        get() = prefs.getBoolean("admin_unlocked", false)
        set(value) = prefs.edit().putBoolean("admin_unlocked", value).apply()

    var notificationHour: Int
        get() = prefs.getInt("notification_hour", 8)
        set(value) = prefs.edit().putInt("notification_hour", value).apply()

    var notificationMinute: Int
        get() = prefs.getInt("notification_minute", 0)
        set(value) = prefs.edit().putInt("notification_minute", value).apply()

    fun resetOnboarding() {
        isOnboardingCompleted = false
    }
}
