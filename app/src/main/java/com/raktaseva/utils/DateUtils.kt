package com.raktaseva.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private const val NINETY_DAYS_MS = 90L * 24 * 60 * 60 * 1000

    fun isEligibleToDonate(lastDonationDate: Long): Boolean {
        if (lastDonationDate == 0L) return true
        return System.currentTimeMillis() - lastDonationDate > NINETY_DAYS_MS
    }

    fun daysUntilEligible(lastDonationDate: Long): Int {
        if (lastDonationDate == 0L) return 0
        val elapsed = System.currentTimeMillis() - lastDonationDate
        val remaining = NINETY_DAYS_MS - elapsed
        return if (remaining <= 0) 0 else (remaining / (24 * 60 * 60 * 1000)).toInt() + 1
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatTimeAgo(timestamp: Long): String {
        val diff = System.currentTimeMillis() - timestamp
        val minutes = diff / (60 * 1000)
        val hours = diff / (60 * 60 * 1000)
        val days = diff / (24 * 60 * 60 * 1000)

        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 7 -> "${days}d ago"
            else -> formatDate(timestamp)
        }
    }
}
