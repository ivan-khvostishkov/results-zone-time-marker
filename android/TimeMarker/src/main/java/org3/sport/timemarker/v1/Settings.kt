package org3.sport.timemarker.v1

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.StringRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ClockSync(val value: String, @StringRes val label: Int) {
    OFF("off", R.string.sync_option_off),
    NTP("ntp", R.string.sync_option_ntp),
    GPS("gps", R.string.sync_option_gps),
    GPS_NTP("gps+ntp", R.string.sync_option_gps_ntp);

    val usesNtp: Boolean get() = this == NTP || this == GPS_NTP
    val usesGps: Boolean get() = this == GPS || this == GPS_NTP

    companion object {
        fun fromValue(value: String?): ClockSync = entries.firstOrNull { it.value == value } ?: NTP
    }
}

data class AppSettings(
    val volumeMark: Boolean = false,
    val clockSync: ClockSync = ClockSync.NTP,
    val tickSound: Boolean = false,
    val markSound: Boolean = true,
)

/**
 * Settings are kept in the default shared preferences file with the same keys as the
 * original PreferenceActivity, so existing users keep their configuration.
 */
class SettingsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun read() = AppSettings(
        volumeMark = prefs.getBoolean(KEY_VOLUME_MARK, false),
        clockSync = ClockSync.fromValue(prefs.getString(KEY_CLOCK_SYNC, ClockSync.NTP.value)),
        tickSound = prefs.getBoolean(KEY_TICK_SOUND, false),
        markSound = prefs.getBoolean(KEY_MARK_SOUND, true),
    )

    fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        prefs.edit()
            .putBoolean(KEY_VOLUME_MARK, next.volumeMark)
            .putString(KEY_CLOCK_SYNC, next.clockSync.value)
            .putBoolean(KEY_TICK_SOUND, next.tickSound)
            .putBoolean(KEY_MARK_SOUND, next.markSound)
            .apply()
        _settings.value = next
    }

    companion object {
        const val KEY_VOLUME_MARK = "volume_mark"
        const val KEY_CLOCK_SYNC = "clock_sync"
        const val KEY_TICK_SOUND = "tick_sound"
        const val KEY_MARK_SOUND = "mark_sound"
    }
}
