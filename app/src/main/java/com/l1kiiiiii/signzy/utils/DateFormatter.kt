package com.l1kiiiiii.signzy.utils

import java.text.SimpleDateFormat
import java.util.Locale

object DateFormatter {
    private val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    private val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

    fun formatDate(dateStr: String): String {
        return try {
            val date = inputFormat.parse(dateStr)
            if (date != null) {
                outputFormat.format(date)
            } else {
                dateStr
            }
        } catch (e: Exception) {
            dateStr
        }
    }
}
