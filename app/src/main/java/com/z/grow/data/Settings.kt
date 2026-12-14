package com.z.grow.data

import android.content.Context
import android.net.Uri
import androidx.core.content.edit
import java.time.MonthDay

data class AppSettings(
    val remindersEnabled: Boolean = false,
    /** Minute of the day reminders are sent. */
    val reminderMinute: Int = 9 * 60,
    val backupUri: Uri? = null,
    val autoBackup: Boolean = false,
    /** Epoch millis of the last successful backup, or 0. */
    val lastBackupMillis: Long = 0,
    /** Where the user grows outdoors, for sowing dates; null until they pick one. */
    val location: GrowLocation? = null,
)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun load() = AppSettings(
        remindersEnabled = prefs.getBoolean(REMINDERS, false),
        reminderMinute = prefs.getInt(REMINDER_MINUTE, 9 * 60),
        backupUri = prefs.getString(BACKUP_URI, null)?.let(Uri::parse),
        autoBackup = prefs.getBoolean(AUTO_BACKUP, false),
        lastBackupMillis = prefs.getLong(LAST_BACKUP, 0),
        location = loadLocation(),
    )

    private fun loadLocation(): GrowLocation? {
        val name = prefs.getString(LOCATION_NAME, null) ?: return null
        val latitude = prefs.getString(LOCATION_LATITUDE, null)?.toDoubleOrNull() ?: return null
        fun monthDay(key: String) = prefs.getString(key, null)?.let { runCatching { MonthDay.parse(it) }.getOrNull() }
        // Locations saved before the damp-autumn setting existed take it from their preset.
        val humid = if (prefs.contains(LOCATION_HUMID_AUTUMN)) {
            prefs.getBoolean(LOCATION_HUMID_AUTUMN, false)
        } else {
            Locations.presets.firstOrNull { it.name == name }?.humidAutumn ?: false
        }
        return GrowLocation(
            name, latitude, monthDay(LOCATION_LAST_FROST), monthDay(LOCATION_FIRST_FROST),
            humidAutumn = humid,
            zone = HardinessZone.fromLabel(prefs.getString(LOCATION_ZONE, null)),
        )
    }

    fun save(settings: AppSettings) = prefs.edit {
        putBoolean(REMINDERS, settings.remindersEnabled)
        putInt(REMINDER_MINUTE, settings.reminderMinute)
        putString(BACKUP_URI, settings.backupUri?.toString())
        putBoolean(AUTO_BACKUP, settings.autoBackup)
        putLong(LAST_BACKUP, settings.lastBackupMillis)
        val location = settings.location
        putString(LOCATION_NAME, location?.name)
        putString(LOCATION_LATITUDE, location?.latitude?.toString())
        putString(LOCATION_LAST_FROST, location?.lastFrost?.toString())
        putString(LOCATION_FIRST_FROST, location?.firstFrost?.toString())
        putBoolean(LOCATION_HUMID_AUTUMN, location?.humidAutumn ?: false)
        putString(LOCATION_ZONE, location?.zone?.label)
    }

    fun setLastBackup(millis: Long) = prefs.edit { putLong(LAST_BACKUP, millis) }

    /** Day the reminder last went out, so a re-run of the worker doesn't notify twice. */
    var lastReminderDay: Long
        get() = prefs.getLong(LAST_REMINDER_DAY, Long.MIN_VALUE)
        set(value) = prefs.edit { putLong(LAST_REMINDER_DAY, value) }

    private companion object {
        const val REMINDERS = "reminders_enabled"
        const val REMINDER_MINUTE = "reminder_minute"
        const val BACKUP_URI = "backup_uri"
        const val AUTO_BACKUP = "auto_backup"
        const val LAST_BACKUP = "last_backup"
        const val LAST_REMINDER_DAY = "last_reminder_day"
        const val LOCATION_NAME = "location_name"
        const val LOCATION_LATITUDE = "location_latitude"
        const val LOCATION_LAST_FROST = "location_last_frost"
        const val LOCATION_FIRST_FROST = "location_first_frost"
        const val LOCATION_HUMID_AUTUMN = "location_humid_autumn"
        const val LOCATION_ZONE = "location_zone"
    }
}
