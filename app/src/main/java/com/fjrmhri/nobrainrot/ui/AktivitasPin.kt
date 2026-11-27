package com.fjrmhri.nobrainrot.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.fjrmhri.nobrainrot.R
import com.fjrmhri.nobrainrot.data.Penyimpanan
import com.fjrmhri.nobrainrot.logika.PengolahPin
import com.fjrmhri.nobrainrot.logika.StatusPercobaan

class AktivitasPin : Activity() {

    private lateinit var penyimpanan: Penyimpanan
    private lateinit var judul: TextView
    private lateinit var masukan: EditText
    private lateinit var galat: TextView
    private lateinit var tombol: Button
    private val handler = Handler(Looper.getMainLooper())
    private var mode = MODE_VERIFIKASI
    private var pinPertama: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.aktivitas_pin)
        penyimpanan = Penyimpanan(this)
        mode = intent.getStringExtra(EKSTRA_MODE) ?: MODE_VERIFIKASI
        if (mode == MODE_BUAT && penyimpanan.pin() != null) mode = MODE_VERIFIKASI
        if (mode == MODE_UBAH && !SesiPin.berlaku()) {
            finish()
            return
        }
        judul = findViewById(R.id.teks_judul)
        masukan = findViewById(R.id.masukan_pin)
        galat = findViewById(R.id.teks_galat)
        tombol = findViewById(R.id.tombol_ok)
        findViewById<TextView>(R.id.teks_lupa).visibility = if (mode == MODE_VERIFIKASI) View.VISIBLE else View.GONE
        judul.setText(
            when (mode) {
                MODE_BUAT -> R.string.pin_buat_judul
                MODE_UBAH -> R.string.pin_ubah_judul
                else -> R.string.pin_verifikasi_judul
            },
        )
        tombol.setOnClickListener { kirim() }
        masukan.setOnEditorActionListener { _, aksi, _ ->
            if (aksi == EditorInfo.IME_ACTION_DONE) {
                kirim()
                true
            } else {
                false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (mode == MODE_VERIFIKASI) perbaruiPenolakan()
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacksAndMessages(null)
    }

    private fun kirim() {
        val pin = masukan.text.toString()
        masukan.setText("")
        when (mode) {
            MODE_VERIFIKASI -> verifikasi(pin)
            else -> buatAtauUbah(pin)
        }
    }

    private fun verifikasi(pin: String) {
        val t = System.currentTimeMillis()
        val status = penyimpanan.percobaanPin()
        if (PengolahPin.ditolak(status, t)) {
            perbaruiPenolakan()
            return
        }
        val tersimpan = penyimpanan.pin() ?: return finish()
        if (PengolahPin.cocok(pin, tersimpan)) {
            penyimpanan.simpanPercobaanPin(StatusPercobaan(0, 0L))
            SesiPin.mulai()
            startActivity(Intent(this, AktivitasPengaturan::class.java))
            finish()
        } else {
            val baru = PengolahPin.setelahGagal(status, t)
            penyimpanan.simpanPercobaanPin(baru)
            if (PengolahPin.ditolak(baru, t)) perbaruiPenolakan() else galat.setText(R.string.pin_salah)
        }
    }

    private fun buatAtauUbah(pin: String) {
        if (!PengolahPin.valid(pin)) {
            galat.setText(R.string.pin_tidak_valid)
            return
        }
        val pertama = pinPertama
        if (pertama == null) {
            pinPertama = pin
            galat.text = ""
            judul.setText(R.string.pin_ulangi_judul)
            return
        }
        if (pertama != pin) {
            pinPertama = null
            galat.setText(R.string.pin_tidak_sama)
            judul.setText(if (mode == MODE_BUAT) R.string.pin_buat_judul else R.string.pin_ubah_judul)
            return
        }
        penyimpanan.simpanPin(PengolahPin.buat(pin))
        penyimpanan.simpanPercobaanPin(StatusPercobaan(0, 0L))
        Toast.makeText(this, R.string.pin_tersimpan, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun perbaruiPenolakan() {
        handler.removeCallbacksAndMessages(null)
        val sisa = penyimpanan.percobaanPin().tolakSampaiMs - System.currentTimeMillis()
        if (sisa <= 0L) {
            if (!masukan.isEnabled) galat.text = ""
            masukan.isEnabled = true
            tombol.isEnabled = true
            return
        }
        masukan.isEnabled = false
        tombol.isEnabled = false
        galat.text = getString(R.string.pin_ditolak, ((sisa + 999L) / 1000L).toInt())
        handler.postDelayed({ perbaruiPenolakan() }, 1000L)
    }

    companion object {
        const val EKSTRA_MODE = "mode"
        const val MODE_BUAT = "buat"
        const val MODE_VERIFIKASI = "verifikasi"
        const val MODE_UBAH = "ubah"
    }
}
