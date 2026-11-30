package com.fjrmhri.nobrainrot.layanan

import android.content.ComponentName
import android.content.Context
import android.provider.Settings

object StatusPenjaga {
    fun aktif(konteks: Context): Boolean {
        val diharapkan = ComponentName(konteks, LayananPenjaga::class.java)
        val nilai = Settings.Secure.getString(konteks.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return nilai.split(':').any { ComponentName.unflattenFromString(it) == diharapkan }
    }
}
