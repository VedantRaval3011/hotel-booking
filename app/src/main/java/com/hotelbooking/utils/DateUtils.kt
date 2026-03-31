package com.hotelbooking.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object DateUtils {

    private val displayFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun formatDisplay(millis: Long): String = displayFormat.format(Date(millis))

    fun parseIsoOrNull(s: String): Long? = try {
        isoFormat.parse(s)?.time
    } catch (e: Exception) {
        null
    }

    fun startOfDay(millis: Long): Long {
        val c = Calendar.getInstance().apply { timeInMillis = millis }
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    fun todayStart(): Long = startOfDay(System.currentTimeMillis())

    fun nightsBetween(checkIn: Long, checkOut: Long): Long {
        val a = startOfDay(checkIn)
        val b = startOfDay(checkOut)
        return TimeUnit.MILLISECONDS.toDays(b - a).coerceAtLeast(0)
    }

    /** MaterialDatePicker returns UTC midnight for the picked calendar date. */
    fun fromMaterialPickerUtcMillis(utcMillis: Long): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        val local = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, utc.get(Calendar.YEAR))
            set(Calendar.MONTH, utc.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utc.get(Calendar.DAY_OF_MONTH))
        }
        return startOfDay(local.timeInMillis)
    }
}
