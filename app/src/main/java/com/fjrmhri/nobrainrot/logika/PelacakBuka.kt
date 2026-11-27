package com.fjrmhri.nobrainrot.logika

class PelacakBuka(private val ambangKembaliMs: Long) {

    private val keluarPada = HashMap<String, Long?>()

    fun tandaiLolos(paket: String) {
        keluarPada[paket] = null
    }

    fun batalkanLolos(paket: String) {
        keluarPada.remove(paket)
    }

    fun sudahLolos(paket: String): Boolean = keluarPada.containsKey(paket)

    fun keluar(paket: String, t: Long) {
        if (keluarPada.containsKey(paket) && keluarPada[paket] == null) keluarPada[paket] = t
    }

    fun kembaliCepat(paket: String, t: Long): Boolean {
        if (!keluarPada.containsKey(paket)) return false
        val keluar = keluarPada[paket] ?: return true
        return t - keluar < ambangKembaliMs
    }

    /** Dipanggil saat masuk paket; status lolos dipertahankan hanya jika kembali cepat. */
    fun masuk(paket: String, t: Long): Boolean {
        val cepat = kembaliCepat(paket, t)
        if (cepat) keluarPada[paket] = null else keluarPada.remove(paket)
        return cepat
    }

    fun reset() = keluarPada.clear()
}
