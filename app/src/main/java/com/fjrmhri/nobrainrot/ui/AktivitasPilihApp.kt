package com.fjrmhri.nobrainrot.ui

import android.content.Intent
import android.os.Bundle
import android.telecom.TelecomManager
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import com.fjrmhri.nobrainrot.R
import com.fjrmhri.nobrainrot.data.Penyimpanan
import com.fjrmhri.nobrainrot.logika.AturanApp

class AktivitasPilihApp : AktivitasTerlindungi() {

    private lateinit var penyimpanan: Penyimpanan
    private lateinit var adapter: AdapterApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.aktivitas_pilih_app)
        penyimpanan = Penyimpanan(this)
        findViewById<android.view.View>(R.id.tombol_kembali).setOnClickListener { finish() }
        adapter = AdapterApp { penyimpanan.simpanAturan(it) }
        val daftar = findViewById<ListView>(R.id.daftar_app)
        daftar.adapter = adapter
        daftar.emptyView = findViewById<TextView>(R.id.teks_memuat)
        findViewById<EditText>(R.id.masukan_cari).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) = adapter.saring(s?.toString() ?: "")
        })
        muat()
    }

    private fun muat() {
        val pm = packageManager
        val aturan = penyimpanan.aturan()
        Thread {
            val dikecualikan = paketDikecualikan()
            val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val hasil = pm.queryIntentActivities(launcher, 0)
                .map { it.activityInfo.applicationInfo }
                .distinctBy { it.packageName }
                .filter { it.packageName !in dikecualikan }
                .map { ai ->
                    InfoApp(
                        ai.packageName,
                        pm.getApplicationLabel(ai).toString(),
                        runCatching { ai.loadIcon(pm) }.getOrNull(),
                        aturan[ai.packageName] ?: AturanApp(ai.packageName, false, false),
                    )
                }
                .sortedWith(compareBy<InfoApp>({ !it.aturan.target }, { it.label.lowercase() }))
            runOnUiThread { if (!isFinishing) adapter.isi(hasil) }
        }.start()
    }

    private fun paketDikecualikan(): Set<String> {
        val s = mutableSetOf(packageName, "com.android.settings")
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        packageManager.resolveActivity(home, 0)?.activityInfo?.packageName?.let { s.add(it) }
        runCatching { getSystemService(TelecomManager::class.java)?.defaultDialerPackage }.getOrNull()?.let { s.add(it) }
        return s
    }
}
