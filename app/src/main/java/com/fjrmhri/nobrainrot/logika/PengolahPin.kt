package com.fjrmhri.nobrainrot.logika

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class PinTersimpan(val hashB64: String, val garamB64: String)

data class StatusPercobaan(val gagal: Int, val tolakSampaiMs: Long)

object PengolahPin {
    private const val ITERASI = 10_000
    private const val PANJANG_KUNCI_BIT = 256
    private const val PANJANG_GARAM = 16
    private val acak = SecureRandom()

    fun valid(pin: String): Boolean =
        pin.length in Konstanta.PIN_MIN..Konstanta.PIN_MAKS && pin.all { it in '0'..'9' }

    fun buat(pin: String): PinTersimpan {
        require(valid(pin)) { "PIN tidak valid" }
        val garam = ByteArray(PANJANG_GARAM).also { acak.nextBytes(it) }
        val enc = Base64.getEncoder()
        return PinTersimpan(enc.encodeToString(hash(pin, garam)), enc.encodeToString(garam))
    }

    fun cocok(pin: String, tersimpan: PinTersimpan): Boolean {
        if (!valid(pin)) return false
        val dec = Base64.getDecoder()
        val garam = dec.decode(tersimpan.garamB64)
        return MessageDigest.isEqual(hash(pin, garam), dec.decode(tersimpan.hashB64))
    }

    fun ditolak(status: StatusPercobaan, t: Long): Boolean = status.tolakSampaiMs > t

    fun setelahGagal(status: StatusPercobaan, t: Long): StatusPercobaan {
        val gagal = status.gagal + 1
        return if (gagal >= Konstanta.PIN_MAKS_GAGAL) {
            StatusPercobaan(0, t + Konstanta.PIN_TOLAK_DETIK * 1000L)
        } else {
            StatusPercobaan(gagal, status.tolakSampaiMs)
        }
    }

    private fun hash(pin: String, garam: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), garam, ITERASI, PANJANG_KUNCI_BIT)
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
