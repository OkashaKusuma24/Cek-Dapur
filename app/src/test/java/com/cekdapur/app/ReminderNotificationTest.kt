package com.cekdapur.app

import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderNotificationTest {

    private fun getNotificationNames(
        names: List<String>
    ): String {
        return when {
            names.isEmpty() -> ""
            names.size == 1 -> names[0]
            names.size == 2 -> "${names[0]} dan ${names[1]}"
            names.size == 3 -> "${names[0]}, ${names[1]}, dan ${names[2]}"
            else -> "${names[0]}, ${names[1]}, dan ${names.size - 2} lainnya"
        }
    }

    @Test
    fun menggabungkanDuaMakanan() {
        assertEquals(
            "Susu dan Yogurt",
            getNotificationNames(listOf("Susu", "Yogurt"))
        )
    }

    @Test
    fun menggabungkanTigaMakanan() {
        assertEquals(
            "Susu, Yogurt, dan Telur",
            getNotificationNames(listOf("Susu", "Yogurt", "Telur"))
        )
    }

    @Test
    fun satuMakananTetapBenar() {
        assertEquals(
            "Susu",
            getNotificationNames(listOf("Susu"))
        )
    }

    @Test
    fun daftarKosongMenghasilkanStringKosong() {
        assertEquals(
            "",
            getNotificationNames(emptyList())
        )
    }
}