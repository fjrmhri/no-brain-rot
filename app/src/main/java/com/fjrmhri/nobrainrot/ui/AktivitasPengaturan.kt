package com.fjrmhri.nobrainrot.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import com.fjrmhri.nobrainrot.R
import com.fjrmhri.nobrainrot.data.Penyimpanan
import com.fjrmhri.nobrainrot.logika.Kodek

class AktivitasPengaturan : AktivitasTerlindungi() {

    private lateinit var penyimpanan: Penyimpanan

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.aktivitas_pengaturan)
        penyimpanan = Penyimpanan(this)
        findViewById<View>(R.id.tombol_kembali).setOnClickListener { finish() }
        menu(R.id.menu_pilih_app, R.string.menu_pilih_app) { startActivity(Intent(this, AktivitasPilihApp::class.java)) }
        menu(R.id.menu_jadwal, R.string.menu_jadwal) { startActivity(Intent(this, AktivitasJadwal::class.java)) }
        menu(R.id.menu_ubah_pin, R.string.menu_ubah_pin) {
            startActivity(Intent(this, AktivitasPin::class.java).putExtra(AktivitasPin.EKSTRA_MODE, AktivitasPin.MODE_UBAH))
        }
    }

    override fun onResume() {
        super.onResume()
        val jumlah = penyimpanan.aturan().values.count { it.target }
        ringkas(R.id.menu_pilih_app, getString(R.string.menu_pilih_app_ringkas, jumlah))
        val rentang = penyimpanan.jadwal().rentang
        ringkas(
            R.id.menu_jadwal,
            if (rentang.isEmpty()) {
                getString(R.string.jadwal_kosong)
            } else {
                rentang.joinToString(", ") { getString(R.string.rentang_format, Kodek.formatJam(it.mulaiMenit), Kodek.formatJam(it.selesaiMenit)) }
            },
        )
    }

    private fun menu(id: Int, judul: Int, aksi: () -> Unit) {
        val v = findViewById<View>(id)
        v.findViewById<TextView>(R.id.teks_menu).setText(judul)
        v.setOnClickListener { aksi() }
    }

    private fun ringkas(id: Int, teks: String) {
        val t = findViewById<View>(id).findViewById<TextView>(R.id.teks_ringkas)
        t.text = teks
        t.visibility = View.VISIBLE
    }
}
