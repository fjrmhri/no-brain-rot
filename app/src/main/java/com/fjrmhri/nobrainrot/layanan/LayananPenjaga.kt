package com.fjrmhri.nobrainrot.layanan

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.view.accessibility.AccessibilityEvent
import android.view.inputmethod.InputMethodManager
import com.fjrmhri.nobrainrot.Catat

class LayananPenjaga : AccessibilityService() {

    private var appDepan: String? = null
    private var layarMenyala = true
    private val paketKeyboard = HashSet<String>()
    private var penerimaLayar: BroadcastReceiver? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        muatPaketKeyboard()
        daftarkanPenerimaLayar()
        Catat.d { "layanan tersambung; keyboard=$paketKeyboard" }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val paket = event.packageName?.toString()
        if (diabaikan(paket)) {
            Catat.d { "abaikan $paket (${event.className})" }
            return
        }
        paket!!
        if (paket == appDepan) return
        Catat.d { "event $paket (${event.className})" }
        val lama = appDepan
        appDepan = paket
        if (lama != null && layarMenyala) saatKeluar(lama)
        if (layarMenyala) saatMasuk(paket)
    }

    override fun onInterrupt() {}

    override fun onUnbind(intent: Intent?): Boolean {
        lepasPenerimaLayar()
        Catat.d { "layanan dilepas" }
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        lepasPenerimaLayar()
        super.onDestroy()
    }

    private fun saatMasuk(paket: String) {
        Catat.d { "masuk $paket" }
    }

    private fun saatKeluar(paket: String) {
        Catat.d { "keluar $paket" }
    }

    private fun diabaikan(paket: String?): Boolean {
        if (paket.isNullOrEmpty()) return true
        if (paket == PAKET_SYSTEMUI) return true
        if (paket in paketKeyboard) return true
        if (paket in PAKET_SISTEM_DIABAIKAN) return true
        return false
    }

    private fun muatPaketKeyboard() {
        paketKeyboard.clear()
        val imm = getSystemService(InputMethodManager::class.java) ?: return
        imm.enabledInputMethodList.forEach { paketKeyboard.add(it.packageName) }
    }

    private fun daftarkanPenerimaLayar() {
        if (penerimaLayar != null) return
        val p = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                when (intent.action) {
                    Intent.ACTION_SCREEN_OFF -> layarMati()
                    Intent.ACTION_USER_PRESENT -> layarTerbuka()
                    Intent.ACTION_SCREEN_ON -> {
                        val kg = getSystemService(KeyguardManager::class.java)
                        if (kg == null || !kg.isKeyguardLocked) layarTerbuka()
                    }
                }
            }
        }
        val f = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(p, f)
        penerimaLayar = p
    }

    private fun lepasPenerimaLayar() {
        penerimaLayar?.let { runCatching { unregisterReceiver(it) } }
        penerimaLayar = null
    }

    private fun layarMati() {
        if (!layarMenyala) return
        layarMenyala = false
        Catat.d { "layar mati" }
        appDepan?.let { saatKeluar(it) }
    }

    private fun layarTerbuka() {
        if (layarMenyala) return
        layarMenyala = true
        Catat.d { "layar terbuka" }
        appDepan?.let { saatMasuk(it) }
    }

    companion object {
        const val PAKET_SYSTEMUI = "com.android.systemui"
        val PAKET_SISTEM_DIABAIKAN: Set<String> = setOf("com.vivo.gamecube")
    }
}
