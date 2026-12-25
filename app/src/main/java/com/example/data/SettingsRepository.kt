package com.example.data

import android.content.Context
import com.example.model.AppSettings
import com.example.model.CareSpeed
import com.example.ui.theme.ShellStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun readSettings(): AppSettings = AppSettings(
        shellStyleId = prefs.getString(KEY_SHELL, ShellStyle.CREAM_SOLAR.id) ?: ShellStyle.CREAM_SOLAR.id,
        careSpeedId = prefs.getString(KEY_SPEED, CareSpeed.ACTIVE.id) ?: CareSpeed.ACTIVE.id,
        notificationsEnabled = prefs.getBoolean(KEY_NOTIFS, true),
        soundEnabled = prefs.getBoolean(KEY_SOUND, true),
        vibrationEnabled = prefs.getBoolean(KEY_VIBRATION, true),
        notifPromptDismissed = prefs.getBoolean(KEY_NOTIF_PROMPT_DISMISSED, false)
    )

    fun setShellStyle(style: ShellStyle) {
        prefs.edit().putString(KEY_SHELL, style.id).apply()
        _settings.value = _settings.value.copy(shellStyleId = style.id)
    }

    fun setCareSpeed(speed: CareSpeed) {
        prefs.edit().putString(KEY_SPEED, speed.id).apply()
        _settings.value = _settings.value.copy(careSpeedId = speed.id)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFS, enabled).apply()
        _settings.value = _settings.value.copy(notificationsEnabled = enabled)
    }

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
        _settings.value = _settings.value.copy(soundEnabled = enabled)
    }

    fun setVibrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VIBRATION, enabled).apply()
        _settings.value = _settings.value.copy(vibrationEnabled = enabled)
    }

    fun dismissNotifPrompt() {
        prefs.edit().putBoolean(KEY_NOTIF_PROMPT_DISMISSED, true).apply()
        _settings.value = _settings.value.copy(notifPromptDismissed = true)
    }

    companion object {
        private const val PREFS_NAME = "pixopet_settings"
        private const val KEY_SHELL = "shell_style"
        private const val KEY_SPEED = "care_speed"
        private const val KEY_NOTIFS = "notifications_enabled"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_VIBRATION = "vibration_enabled"
        private const val KEY_NOTIF_PROMPT_DISMISSED = "notif_prompt_dismissed"
    }
}
