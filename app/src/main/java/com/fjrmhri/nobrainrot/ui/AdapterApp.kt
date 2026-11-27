package com.fjrmhri.nobrainrot.ui

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import com.fjrmhri.nobrainrot.R
import com.fjrmhri.nobrainrot.logika.AturanApp

class InfoApp(val paket: String, val label: String, val ikon: Drawable?, var aturan: AturanApp)

class AdapterApp(private val ubah: (AturanApp) -> Unit) : BaseAdapter() {

    private var semua: List<InfoApp> = emptyList()
    private var tampil: List<InfoApp> = emptyList()
    private var saringan = ""

    fun isi(daftar: List<InfoApp>) {
        semua = daftar
        saring(saringan)
    }

    fun saring(teks: String) {
        saringan = teks.trim()
        tampil = if (saringan.isEmpty()) {
            semua
        } else {
            semua.filter { it.label.contains(saringan, ignoreCase = true) || it.paket.contains(saringan, ignoreCase = true) }
        }
        notifyDataSetChanged()
    }

    override fun getCount() = tampil.size

    override fun getItem(posisi: Int) = tampil[posisi]

    override fun getItemId(posisi: Int) = posisi.toLong()

    override fun getView(posisi: Int, lama: View?, induk: ViewGroup): View {
        val v = lama ?: LayoutInflater.from(induk.context).inflate(R.layout.baris_app, induk, false)
        val info = tampil[posisi]
        v.findViewById<ImageView>(R.id.gambar_ikon).setImageDrawable(info.ikon)
        v.findViewById<TextView>(R.id.teks_label).text = info.label
        v.findViewById<TextView>(R.id.teks_paket).text = info.paket
        val sesi = v.findViewById<CheckBox>(R.id.centang_sesi)
        val jadwal = v.findViewById<CheckBox>(R.id.centang_jadwal)
        sesi.setOnCheckedChangeListener(null)
        jadwal.setOnCheckedChangeListener(null)
        sesi.isChecked = info.aturan.batasSesi
        jadwal.isChecked = info.aturan.ikutJadwal
        sesi.setOnCheckedChangeListener { _, c ->
            info.aturan = info.aturan.copy(batasSesi = c)
            ubah(info.aturan)
        }
        jadwal.setOnCheckedChangeListener { _, c ->
            info.aturan = info.aturan.copy(ikutJadwal = c)
            ubah(info.aturan)
        }
        return v
    }
}
