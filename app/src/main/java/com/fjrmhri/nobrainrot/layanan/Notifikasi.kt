package com.fjrmhri.nobrainrot.layanan

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.fjrmhri.nobrainrot.R

object Notifikasi {
    private const val KANAL = "penjaga"
    private const val ID = 1

    fun tampilkanLayananMati(konteks: Context) {
        val nm = konteks.getSystemService(NotificationManager::class.java) ?: return
        nm.createNotificationChannel(
            NotificationChannel(KANAL, konteks.getString(R.string.kanal_penjaga), NotificationManager.IMPORTANCE_DEFAULT),
        )
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val pi = PendingIntent.getActivity(konteks, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(konteks, KANAL)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(konteks.getString(R.string.notif_mati_judul))
            .setContentText(konteks.getString(R.string.notif_mati_isi))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        runCatching { nm.notify(ID, n) }
    }

    fun batalkan(konteks: Context) {
        konteks.getSystemService(NotificationManager::class.java)?.cancel(ID)
    }
}
