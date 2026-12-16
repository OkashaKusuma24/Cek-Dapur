package com.cekdapur.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReminderScheduleTest {

    private fun shouldNotify(
        today: LocalDate,
        expiryDate: LocalDate,
        daysBefore: Int
    ): Boolean {
        val reminderStartDate = expiryDate.minusDays(daysBefore.toLong())

        return today >= reminderStartDate &&
                today.isBefore(expiryDate)
    }

    @Test
    fun belumMasukPeriodePengingat() {
        val today = LocalDate.parse("2026-12-12")
        val expiryDate = LocalDate.parse("2026-12-16")

        assertFalse(shouldNotify(today, expiryDate, 3))
    }

    @Test
    fun mulaiMengingatkanPadaH3() {
        val today = LocalDate.parse("2026-12-13")
        val expiryDate = LocalDate.parse("2026-12-16")

        assertTrue(shouldNotify(today, expiryDate, 3))
    }

    @Test
    fun tetapMengingatkanPadaH2() {
        val today = LocalDate.parse("2026-12-14")
        val expiryDate = LocalDate.parse("2026-12-16")

        assertTrue(shouldNotify(today, expiryDate, 3))
    }

    @Test
    fun tetapMengingatkanPadaH1() {
        val today = LocalDate.parse("2026-12-15")
        val expiryDate = LocalDate.parse("2026-12-16")

        assertTrue(shouldNotify(today, expiryDate, 3))
    }

    @Test
    fun tidakMengingatkanPadaHariKedaluwarsa() {
        val today = LocalDate.parse("2026-12-16")
        val expiryDate = LocalDate.parse("2026-12-16")

        assertFalse(shouldNotify(today, expiryDate, 3))
    }
}