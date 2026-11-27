package com.fjrmhri.nobrainrot.logika

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek

class KodekTest {

    @Test
    fun aturanBolakBalik() {
        val a = AturanApp("com.instagram.android", true, false)
        assertEquals("com.instagram.android:1:0", Kodek.aturanKeTeks(a))
        assertEquals(a, Kodek.aturanDariTeks("com.instagram.android:1:0"))
        assertNull(Kodek.aturanDariTeks("rusak"))
    }

    @Test
    fun rentangBolakBalik() {
        val r = listOf(Rentang(420, 720), Rentang(1320, 300))
        assertEquals("420-720;1320-300", Kodek.rentangKeTeks(r))
        assertEquals(r, Kodek.rentangDariTeks("420-720;1320-300"))
        assertEquals(emptyList<Rentang>(), Kodek.rentangDariTeks(""))
        assertEquals(listOf(Rentang(1, 2)), Kodek.rentangDariTeks("5-5;1-2;x"))
        assertEquals(r, Kodek.rentangDariJamTeks("0700-1200;2200-0500"))
    }

    @Test
    fun hariBolakBalik() {
        assertEquals("135", Kodek.hariKeTeks(setOf(DayOfWeek.FRIDAY, DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY)))
        assertEquals(DayOfWeek.values().toSet(), Kodek.hariDariTeks(null))
        assertEquals(emptySet<DayOfWeek>(), Kodek.hariDariTeks(""))
        assertEquals(setOf(DayOfWeek.SUNDAY), Kodek.hariDariTeks("7"))
    }

    @Test
    fun sesiBolakBalik() {
        val a = StatusSesi(20000L, 5000L, null)
        val b = StatusSesi(20000L, 5000L, 123L)
        assertEquals("20000:5000:-", Kodek.sesiKeTeks(a))
        assertEquals(a, Kodek.sesiDariTeks("20000:5000:-"))
        assertEquals(b, Kodek.sesiDariTeks(Kodek.sesiKeTeks(b)))
        assertNull(Kodek.sesiDariTeks("x"))
    }

    @Test
    fun formatJam() {
        assertEquals("07.05", Kodek.formatJam(425))
        assertEquals("23.59", Kodek.formatJam(1439))
    }
}
