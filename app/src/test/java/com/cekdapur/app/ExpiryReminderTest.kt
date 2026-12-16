package com.cekdapur.app

import java.time.LocalDate
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull

class ExpiryReminderTest {

    @Test
    fun expiryWithinThreeDaysShouldBeWarning() {
        val expiryDate = LocalDate.now().plusDays(3).toString()

        val result = calculateExpiryReminder(expiryDate)

        assertEquals(ExpiryStatus.WARNING, result?.status)
        assertEquals(3L, result?.daysRemaining)
    }

    @Test
    fun expiryMoreThanThreeDaysShouldBeSafe() {
        val expiryDate = LocalDate.now().plusDays(5).toString()

        val result = calculateExpiryReminder(expiryDate)

        assertEquals(ExpiryStatus.SAFE, result?.status)
    }

    @Test
    fun expiredItemShouldBeExpired() {
        val expiryDate = LocalDate.now().minusDays(1).toString()

        val result = calculateExpiryReminder(expiryDate)

        assertEquals(ExpiryStatus.EXPIRED, result?.status)
    }

    @Test
    fun invalidDateShouldReturnNull() {
        val result = calculateExpiryReminder("tanggal-salah")

        assertNull(result)
    }

    @Test
    fun negativeWarningDaysShouldReturnNull() {
        val result = calculateExpiryReminder(
            LocalDate.now().toString(),
            -1
        )

        assertNull(result)
    }
}