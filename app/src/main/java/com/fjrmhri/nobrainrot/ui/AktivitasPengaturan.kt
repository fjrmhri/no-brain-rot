package com.fjrmhri.nobrainrot.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import com.fjrmhri.nobrainrot.R
import com.fjrmhri.nobrainrot.data.Penyimpanan
import com.fjrmhri.nobrainrot.logika.Kodek

class AktivitasPengaturan : AktivitasTerlindungi() {

    private lateinit var penyimpanan: Penyimpanan

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.aktivitas_pengaturan)
        penyimpanan = Penyimpanan(this)
        findViewById<Button>(R.id.tombol_pilih_app).setOnClickListener {
            startActivity(Intent(this, AktivitasPilihApp::class.java))
        }
        findViewById<Button>(R.id.tombol_jadwal).setOnClickListener {
            startActivity(Intent(this, AktivitasJadwal::class.java))
        }
        findViewById<Button>(R.id.tombol_ubah_pin).setOnClickListener {
            startActivity(Intent(this, AktivitasPin::class.java).putExtra(AktivitasPin.EKSTRA_MODE, AktivitasPin.MODE_UBAH))
        }
    }

    override fun onResume() {
        super.onResume()
        val jumlah = penyimpanan.aturan().values.count { it.target }
        findViewById<Button>(R.id.tombol_pilih_app).text = getString(R.string.menu_pilih_app, jumlah)
        val rentang = penyimpanan.jadwal().rentang
        val ringkas = if (rentang.isEmpty()) {
            getString(R.string.jadwal_kosong)
        } else {
            rentang.joinToString(", ") { getString(R.string.rentang_format, Kodek.formatJam(it.mulaiMenit), Kodek.formatJam(it.selesaiMenit)) }
        }
        findViewById<Button>(R.id.tombol_jadwal).text = getString(R.string.menu_jadwal, ringkas)
    }
}
