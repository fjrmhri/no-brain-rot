package com.fjrmhri.nobrainrot.layanan

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Setelah HP menyala atau app diperbarui: beri notifikasi bila penjaga tidak aktif.
 * Keberadaan receiver ini juga membuat app tampil di daftar "Mulai otomatis" Funtouch OS.
 */
class PenerimaSistem : BroadcastReceiver() {
    override fun onReceive(konteks: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        if (!StatusPenjaga.aktif(konteks)) Notifikasi.tampilkanLayananMati(konteks)
    }
}
