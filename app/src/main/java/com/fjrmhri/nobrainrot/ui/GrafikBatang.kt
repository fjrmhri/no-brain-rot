package com.fjrmhri.nobrainrot.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import com.fjrmhri.nobrainrot.R

/** Tujuh batang jumlah buka; batang terakhir (hari ini) berwarna aksen. */
class GrafikBatang @JvmOverloads constructor(konteks: Context, attrs: AttributeSet? = null) : View(konteks, attrs) {

    private val kerapatan = resources.displayMetrics.density
    private val tinggiBatang = 40f * kerapatan
    private val jarak = 6f * kerapatan
    private val jarakLabel = 8f * kerapatan
    private val sudut = 2f * kerapatan
    private val catBatang = Paint(Paint.ANTI_ALIAS_FLAG)
    private val catLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.MONOSPACE
        textSize = 10f * resources.displayMetrics.scaledDensity
        color = konteks.getColor(R.color.teks_redup)
        textAlign = Paint.Align.CENTER
    }
    private val warnaBatang = konteks.getColor(R.color.teks)
    private val warnaHariIni = konteks.getColor(R.color.aksen)
    private val kotak = RectF()
    private var nilai = IntArray(0)
    private var label = emptyList<String>()

    fun isi(nilaiBaru: IntArray, labelBaru: List<String>) {
        nilai = nilaiBaru
        label = labelBaru
        contentDescription = labelBaru.zip(nilaiBaru.toList()).joinToString(", ") { (l, n) -> "$l $n" }
        invalidate()
    }

    override fun onMeasure(lebarSpec: Int, tinggiSpec: Int) {
        val tinggi = (tinggiBatang + jarakLabel - catLabel.ascent() + catLabel.descent()).toInt() + paddingTop + paddingBottom
        setMeasuredDimension(getDefaultSize(suggestedMinimumWidth, lebarSpec), tinggi)
    }

    override fun onDraw(kanvas: Canvas) {
        if (nilai.isEmpty()) return
        val n = nilai.size
        val lebarKolom = (width - paddingLeft - paddingRight - jarak * (n - 1)) / n
        val maks = maxOf(1, nilai.max())
        val dasar = paddingTop + tinggiBatang
        nilai.forEachIndexed { i, v ->
            val kiri = paddingLeft + i * (lebarKolom + jarak)
            val tinggi = maxOf(0.04f, v.toFloat() / maks) * tinggiBatang
            catBatang.color = if (i == n - 1) warnaHariIni else warnaBatang
            kotak.set(kiri, dasar - tinggi, kiri + lebarKolom, dasar)
            kanvas.drawRoundRect(kotak, sudut, sudut, catBatang)
            label.getOrNull(i)?.let {
                kanvas.drawText(it, kiri + lebarKolom / 2, dasar + jarakLabel - catLabel.ascent(), catLabel)
            }
        }
    }
}
