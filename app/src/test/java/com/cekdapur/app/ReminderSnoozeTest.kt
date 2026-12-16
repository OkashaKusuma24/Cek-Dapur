package com.cekdapur.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReminderSnoozeTest {

    private fun isSnoozed(
        today: LocalDate,
        snoozedUntil: LocalDate?
    ): Boolean {
        return snoozedUntil != null &&
                today.isBefore(snoozedUntil)
    }

    @Test
    fun makananMasihDitunda() {
        val today = LocalDate.parse("2026-12-16")
        val snoozedUntil = LocalDate.parse("2026-12-17")

        assertTrue(isSnoozed(today, snoozedUntil))
    }

    @Test
    fun makananMunculPadaTanggalSnooze() {
        val today = LocalDate.parse("2026-12-17")
        val snoozedUntil = LocalDate.parse("2026-12-17")

        assertFalse(isSnoozed(today, snoozedUntil))
    }

    @Test
    fun makananMunculSetelahTanggalSnooze() {
        val today = LocalDate.parse("2026-12-18")
        val snoozedUntil = LocalDate.parse("2026-12-17")

        assertFalse(isSnoozed(today, snoozedUntil))
    }

    @Test
    fun makananTanpaSnoozeTetapMuncul() {
        val today = LocalDate.parse("2026-12-16")

        assertFalse(isSnoozed(today, null))
    }
}