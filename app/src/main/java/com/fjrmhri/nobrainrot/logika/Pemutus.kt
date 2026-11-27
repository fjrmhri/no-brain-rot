package com.fjrmhri.nobrainrot.logika

object Pemutus {

    fun putuskan(
        aturan: AturanApp,
        t: Long,
        penilai: PenilaiJadwal,
        kunciSampaiMs: Long,
        kembaliCepat: Boolean,
        sisaSesiMs: Long,
    ): Aksi {
        if (aturan.ikutJadwal && penilai.sedangAktif(t)) {
            return Aksi.Blokir(AlasanBlokir.JADWAL, penilai.akhirBlokir(t))
        }
        if (aturan.batasSesi && kunciSampaiMs > t) {
            return Aksi.Blokir(AlasanBlokir.KUNCI, kunciSampaiMs)
        }
        if (kembaliCepat) {
            if (!aturan.batasSesi) return Aksi.Izinkan
            if (sisaSesiMs > 0L) return Aksi.LanjutSesi(sisaSesiMs)
        }
        return Aksi.TampilJeda
    }

    fun setelahJeda(aturan: AturanApp, sisaSesiMs: Long): Aksi = when {
        aturan.batasSesi && sisaSesiMs > 0L -> Aksi.LanjutSesi(sisaSesiMs)
        aturan.batasSesi -> Aksi.TampilPilihDurasi
        else -> Aksi.Izinkan
    }
}
