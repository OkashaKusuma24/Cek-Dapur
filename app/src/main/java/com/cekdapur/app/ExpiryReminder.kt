
package com.cekdapur.app

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class ExpiryStatus {
    SAFE,
    WARNING,
    EXPIRED
}

data class ExpiryReminder(
    val daysRemaining: Long,
    val status: ExpiryStatus
)

fun calculateExpiryReminder(
    expiryDate: String,
    warningDays: Int = 3
): ExpiryReminder? {
    return try {
        require(warningDays >= 0) {
            "Warning days tidak boleh negatif"
        }

        val expiry = LocalDate.parse(expiryDate)
        val today = LocalDate.now()

        val daysRemaining = ChronoUnit.DAYS.between(
            today,
            expiry
        )

        val status = when {
            daysRemaining < 0 -> ExpiryStatus.EXPIRED
            daysRemaining <= warningDays -> ExpiryStatus.WARNING
            else -> ExpiryStatus.SAFE
        }

        ExpiryReminder(
            daysRemaining = daysRemaining,
            status = status
        )

    } catch (e: Exception) {
        null
    }
}