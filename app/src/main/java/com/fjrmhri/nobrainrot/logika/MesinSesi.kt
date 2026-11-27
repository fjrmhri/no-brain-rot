package com.fjrmhri.nobrainrot.logika

import java.time.Instant
import java.time.ZoneId

data class HasilPulih(val sesi: StatusSesi?, val kunciSampaiMs: Long?)

class MesinSesi(private val konfigurasi: KonfigurasiWaktu, private val zona: ZoneId) {

    fun hariEpoch(t: Long): Long = Instant.ofEpochMilli(t).atZone(zona).toLocalDate().toEpochDay()

    fun mulai(durasiMenit: Int, t: Long): StatusSesi =
        StatusSesi(hariEpoch(t), durasiMenit * konfigurasi.msPerMenit, t)

    fun lanjut(sesi: StatusSesi, t: Long): StatusSesi =
        if (sesi.berjalan) sesi else sesi.copy(berjalanSejakMs = t)

    fun jeda(sesi: StatusSesi, t: Long): StatusSesi {
        val sejak = sesi.berjalanSejakMs ?: return sesi
        return StatusSesi(sesi.hariEpoch, maxOf(0L, sesi.sisaMs - maxOf(0L, t - sejak)), null)
    }

    fun sisaSaatIni(sesi: StatusSesi, t: Long): Long {
        val sejak = sesi.berjalanSejakMs ?: return sesi.sisaMs
        return maxOf(0L, sesi.sisaMs - maxOf(0L, t - sejak))
    }

    fun waktuHabis(sesi: StatusSesi): Long? = sesi.berjalanSejakMs?.let { it + sesi.sisaMs }

    /** Sesi yang masih berlaku pada t; null jika tidak ada, sisa nol, atau milik hari lain. */
    fun berlaku(sesi: StatusSesi?, t: Long): StatusSesi? {
        if (sesi == null) return null
        if (sesi.berjalan) return sesi
        if (sesi.hariEpoch != hariEpoch(t)) return null
        if (sesi.sisaMs <= 0L) return null
        return sesi
    }

    fun kunciSampai(habisMs: Long): Long = habisMs + konfigurasi.lamaKunciMs

    fun pulihkan(sesi: StatusSesi?, t: Long): HasilPulih {
        if (sesi == null) return HasilPulih(null, null)
        val sejak = sesi.berjalanSejakMs ?: return HasilPulih(sesi, null)
        val habis = sejak + sesi.sisaMs
        if (habis <= t) return HasilPulih(null, kunciSampai(habis))
        return HasilPulih(StatusSesi(sesi.hariEpoch, sesi.sisaMs - maxOf(0L, t - sejak), null), null)
    }
}
