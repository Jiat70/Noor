package com.example.ui.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object FormatUtils {

    fun formatTime(epochMillis: Long, timeZoneId: String, withSeconds: Boolean = false): String {
        val pattern = if (withSeconds) "HH:mm:ss" else "HH:mm"
        val sdf = SimpleDateFormat(pattern, Locale.US)
        sdf.timeZone = TimeZone.getTimeZone(timeZoneId)
        return sdf.format(Date(epochMillis))
    }

    fun formatDateTime(epochMillis: Long, timeZoneId: String): String {
        val sdf = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone(timeZoneId)
        return sdf.format(Date(epochMillis))
    }

    fun formatDate(epochMillis: Long, timeZoneId: String): String {
        val sdf = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone(timeZoneId)
        return sdf.format(Date(epochMillis))
    }

    fun formatCountdown(remainingMillis: Long): String {
        val totalSec = (remainingMillis.coerceAtLeast(0L)) / 1000L
        val days = totalSec / 86400L
        val hours = (totalSec % 86400L) / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L
        return if (days > 0) {
            String.format(Locale.US, "%dd %02dh %02dm %02ds", days, hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
        }
    }

    fun toArabicIndicDigits(number: Int): String {
        val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { ch ->
            if (ch in '0'..'9') digits[ch - '0'] else ch
        }.joinToString("")
    }
}
