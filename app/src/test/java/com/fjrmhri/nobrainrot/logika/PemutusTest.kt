package com.fjrmhri.nobrainrot.logika

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek

class PemutusTest {

    private val t = waktu(23, 9, 0)
    private val jadwalAktif = PenilaiJadwal(JadwalBlokir(listOf(Rentang(menit(8, 0), menit(10, 0))), DayOfWeek.values().toSet()), ZONA)
    private val jadwalTidakAktif = PenilaiJadwal(JadwalBlokir(listOf(Rentang(menit(13, 0), menit(14, 0))), DayOfWeek.values().toSet()), ZONA)
    private val keduanya = AturanApp("ig", batasSesi = true, ikutJadwal = true)
    private val hanyaJadwal = AturanApp("ig", batasSesi = false, ikutJadwal = true)
    private val hanyaSesi = AturanApp("ig", batasSesi = true, ikutJadwal = false)

    @Test
    fun jadwalMengalahkanKunci() {
        val a = Pemutus.putuskan(keduanya, t, jadwalAktif, t + 999_999L, true, 5_000L)
        assertEquals(Aksi.Blokir(AlasanBlokir.JADWAL, waktu(23, 10, 0)), a)
    }

    @Test
    fun kunciMengalahkanKembaliCepat() {
        val a = Pemutus.putuskan(keduanya, t, jadwalTidakAktif, t + 1_000L, true, 5_000L)
        assertEquals(Aksi.Blokir(AlasanBlokir.KUNCI, t + 1_000L), a)
    }

    @Test
    fun kembaliCepatMengalahkanJeda() {
        assertEquals(Aksi.LanjutSesi(5_000L), Pemutus.putuskan(keduanya, t, jadwalTidakAktif, 0L, true, 5_000L))
        assertEquals(Aksi.TampilJeda, Pemutus.putuskan(keduanya, t, jadwalTidakAktif, 0L, false, 5_000L))
    }

    @Test
    fun kunciKedaluwarsaTidakMemblokir() {
        assertEquals(Aksi.TampilJeda, Pemutus.putuskan(hanyaSesi, t, jadwalTidakAktif, t, false, 0L))
    }

    @Test
    fun jadwalAktifTidakBerlakuJikaTidakIkutJadwal() {
        assertEquals(Aksi.TampilJeda, Pemutus.putuskan(hanyaSesi, t, jadwalAktif, 0L, false, 0L))
    }

    @Test
    fun kunciTidakBerlakuJikaTanpaBatasSesi() {
        assertEquals(Aksi.TampilJeda, Pemutus.putuskan(hanyaJadwal, t, jadwalTidakAktif, t + 5_000L, false, 0L))
    }

    @Test
    fun hanyaJadwalDiLuarJadwalJedaLaluIzinkan() {
        assertEquals(Aksi.TampilJeda, Pemutus.putuskan(hanyaJadwal, t, jadwalTidakAktif, 0L, false, 0L))
        assertEquals(Aksi.Izinkan, Pemutus.setelahJeda(hanyaJadwal, 0L))
        assertEquals(Aksi.Izinkan, Pemutus.putuskan(hanyaJadwal, t, jadwalTidakAktif, 0L, true, 0L))
    }

    @Test
    fun batasSesiDenganSisaLanjutSesi() {
        assertEquals(Aksi.LanjutSesi(7_000L), Pemutus.setelahJeda(hanyaSesi, 7_000L))
    }

    @Test
    fun batasSesiTanpaSisaPilihDurasi() {
        assertEquals(Aksi.TampilPilihDurasi, Pemutus.setelahJeda(hanyaSesi, 0L))
    }

    @Test
    fun kembaliCepatTanpaSisaSesiTetapJeda() {
        assertEquals(Aksi.TampilJeda, Pemutus.putuskan(hanyaSesi, t, jadwalTidakAktif, 0L, true, 0L))
    }
}
