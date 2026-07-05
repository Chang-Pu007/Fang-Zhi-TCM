package com.tcm.casebook.util

import java.text.SimpleDateFormat
import java.util.*

object DateUtil {
    fun formatDate(timestamp: Long): String {
        if (timestamp <= 0) return ""
        return SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(Date(timestamp))
    }

    fun formatDateTime(timestamp: Long): String {
        if (timestamp <= 0) return ""
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).format(Date(timestamp))
    }

    fun calculateAge(birthDate: Long): Int {
        if (birthDate <= 0) return 0
        val birth = Calendar.getInstance().apply { timeInMillis = birthDate }
        val now = Calendar.getInstance()
        var age = now.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
        if (now.get(Calendar.DAY_OF_YEAR) < birth.get(Calendar.DAY_OF_YEAR)) {
            age--
        }
        return if (age < 0) 0 else age
    }

    fun parseDate(str: String): Long {
        return try {
            SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).parse(str)?.time ?: 0
        } catch (e: Exception) {
            0
        }
    }
}
