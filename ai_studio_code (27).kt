package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object PersianFormat {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun digits(value: String): String {
        val sb = StringBuilder(value.length)
        for (ch in value) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun number(value: Int): String = digits(value.toString())

    fun percent(fraction: Float): String {
        val pct = (fraction.coerceIn(0f, 1f) * 100f).toInt()
        return "${number(pct)}٪"
    }

    /**
     * Wraps English words or sentences in Unicode Left-to-Right Isolate (LRI...PDI)
     * so they stay properly ordered inside RTL Persian text.
     */
    fun ltr(english: String): String = "\u2066$english\u2069"

    fun todayKey(offsetDays: Int = 0): String {
        val cal = Calendar.getInstance()
        if (offsetDays != 0) cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun shortWeekdayPersian(dateKey: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = sdf.parse(dateKey) ?: return ""
            val cal = Calendar.getInstance().apply { time = date }
            when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SATURDAY -> "ش"
                Calendar.SUNDAY -> "ی"
                Calendar.MONDAY -> "د"
                Calendar.TUESDAY -> "س"
                Calendar.WEDNESDAY -> "چ"
                Calendar.THURSDAY -> "پ"
                Calendar.FRIDAY -> "ج"
                else -> ""
            }
        } catch (_: Exception) {
            ""
        }
    }

    fun daysDifference(fromKey: String, toKey: String): Int {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val from = sdf.parse(fromKey) ?: return 999
            val to = sdf.parse(toKey) ?: return 999
            val diffMs = to.time - from.time
            (diffMs / (1000L * 60L * 60L * 24L)).toInt()
        } catch (_: Exception) {
            999
        }
    }
}