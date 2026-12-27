package com.tidyhome.launcher.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AgendaEvent(
    val id: Long,
    val title: String,
    val startMs: Long,
    val endMs: Long,
    val allDay: Boolean,
)

data class BatteryStorageStatus(
    val batteryPercent: Int = 0,
    val isCharging: Boolean = false,
    val freeStorageGb: Float = 0f,
    val totalStorageGb: Float = 0f,
) {
    val usedStorageGb: Float
        get() = (totalStorageGb - freeStorageGb).coerceAtLeast(0f)

    val usedFraction: Float
        get() = if (totalStorageGb > 0f) (usedStorageGb / totalStorageGb).coerceIn(0f, 1f) else 0f
}

/**
 * Strictly on-device readers for the Local Left-of-Home Panel.
 * Zero network calls, zero telemetry, optional READ_CALENDAR only when granted by the user.
 */
object LocalPanelHelper {

    fun hasCalendarPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED

    fun loadTodayAgenda(context: Context, maxEvents: Int = 6): List<AgendaEvent> {
        if (!hasCalendarPermission(context)) return emptyList()
        return runCatching {
            val startOfDay = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val endOfDay = startOfDay + 24L * 60L * 60L * 1000L - 1L

            val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(builder, startOfDay)
            ContentUris.appendId(builder, endOfDay)

            val projection = arrayOf(
                CalendarContract.Instances.EVENT_ID,
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.END,
                CalendarContract.Instances.ALL_DAY,
            )

            val events = mutableListOf<AgendaEvent>()
            context.contentResolver.query(
                builder.build(),
                projection,
                null,
                null,
                "${CalendarContract.Instances.BEGIN} ASC",
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.EVENT_ID)
                val titleIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
                val beginIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
                val endIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.END)
                val allDayIdx = cursor.getColumnIndexOrThrow(CalendarContract.Instances.ALL_DAY)
                while (cursor.moveToNext() && events.size < maxEvents) {
                    val title = cursor.getString(titleIdx)?.trim().orEmpty().ifBlank { "Untitled event" }
                    events.add(
                        AgendaEvent(
                            id = cursor.getLong(idIdx),
                            title = title,
                            startMs = cursor.getLong(beginIdx),
                            endMs = cursor.getLong(endIdx),
                            allDay = cursor.getInt(allDayIdx) == 1,
                        ),
                    )
                }
            }
            events
        }.getOrDefault(emptyList())
    }

    fun readBatteryAndStorage(context: Context): BatteryStorageStatus {
        val batteryIntent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 0
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val (freeGb, totalGb) = runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.totalBytes.toFloat() / (1024f * 1024f * 1024f)
            val free = stat.availableBytes.toFloat() / (1024f * 1024f * 1024f)
            free to total
        }.getOrDefault(0f to 0f)

        return BatteryStorageStatus(
            batteryPercent = pct,
            isCharging = charging,
            freeStorageGb = freeGb,
            totalStorageGb = totalGb,
        )
    }

    fun formatEventTime(event: AgendaEvent, use24Hour: Boolean = false): String {
        if (event.allDay) return "All day"
        val pattern = if (use24Hour) "HH:mm" else "h:mm a"
        val fmt = SimpleDateFormat(pattern, Locale.getDefault())
        return "${fmt.format(Date(event.startMs))} – ${fmt.format(Date(event.endMs))}"
    }

    fun formatStorageSummary(status: BatteryStorageStatus): String {
        if (status.totalStorageGb <= 0f) return "Storage unavailable"
        return String.format(Locale.US, "%.1f GB free of %.0f GB", status.freeStorageGb, status.totalStorageGb)
    }
}
