package com.fjrmhri.nobrainrot

import android.util.Log

object Catat {
    const val TAG = "NoBrainRot"

    /** Level E karena Funtouch memasang log.tag=E sehingga level lebih rendah dibuang. Hanya aktif di debug. */
    inline fun d(pesan: () -> String) {
        if (BuildConfig.DEBUG) Log.e(TAG, pesan())
    }
}
