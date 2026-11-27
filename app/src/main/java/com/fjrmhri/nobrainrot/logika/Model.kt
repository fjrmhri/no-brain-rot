package com.fjrmhri.nobrainrot.logika

import java.time.DayOfWeek

data class AturanApp(val paket: String, val batasSesi: Boolean, val ikutJadwal: Boolean) {
    val target: Boolean get() = batasSesi || ikutJadwal
}

data class Rentang(val mulaiMenit: Int, val selesaiMenit: Int) {
    init {
        require(mulaiMenit in 0..1439 && selesaiMenit in 0..1439) { "menit di luar 0..1439" }
        require(mulaiMenit != selesaiMenit) { "mulai sama dengan selesai" }
    }

    val lintasTengahMalam: Boolean get() = selesaiMenit < mulaiMenit
}

data class JadwalBlokir(val rentang: List<Rentang>, val hariAktif: Set<DayOfWeek>) {
    companion object {
        val KOSONG = JadwalBlokir(emptyList(), DayOfWeek.values().toSet())
    }
}

data class StatusSesi(val hariEpoch: Long, val sisaMs: Long, val berjalanSejakMs: Long?) {
    val berjalan: Boolean get() = berjalanSejakMs != null
}

data class KonfigurasiWaktu(val msPerMenit: Long, val jedaMs: Long, val ambangKembaliMs: Long) {
    val lamaKunciMs: Long get() = Konstanta.LAMA_KUNCI_MENIT * msPerMenit

    companion object {
        fun dari(msPerMenit: Long) = KonfigurasiWaktu(
            msPerMenit = msPerMenit,
            jedaMs = Konstanta.JEDA_DETIK * 1000L,
            ambangKembaliMs = Konstanta.AMBANG_KEMBALI_DETIK * 1000L,
        )
    }
}

enum class AlasanBlokir { JADWAL, KUNCI }

sealed class Aksi {
    object Izinkan : Aksi() {
        override fun toString() = "Izinkan"
    }

    object TampilJeda : Aksi() {
        override fun toString() = "TampilJeda"
    }

    object TampilPilihDurasi : Aksi() {
        override fun toString() = "TampilPilihDurasi"
    }

    data class LanjutSesi(val sisaMs: Long) : Aksi()
    data class Blokir(val alasan: AlasanBlokir, val sampaiMs: Long) : Aksi()
}
