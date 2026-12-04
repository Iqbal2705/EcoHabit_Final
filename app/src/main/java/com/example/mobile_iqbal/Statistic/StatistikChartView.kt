
package com.example.mobile_iqbal.Statistic

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class StatistikChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Data awal (ditampilkan sebelum setData dipanggil)
    private var labels = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun"
    )

    private var data1 = floatArrayOf(58f, 37f, 81f, 42f, 34f, 60f)
    private var data2 = floatArrayOf(72f, 36f, 39f, 89f, 95f, 88f)
    private var data3 = floatArrayOf(82f, 36f, 51f, 50f, 86f, 72f)

    // Mengganti data grafik, lalu meminta View menggambar ulang
    fun setData(
        labelsBaru: Array<String>,
        dataBaru1: FloatArray,
        dataBaru2: FloatArray,
        dataBaru3: FloatArray
    ) {
        // Memastikan jumlah data sama dengan jumlah label
        val jumlah = minOf(
            labelsBaru.size,
            dataBaru1.size,
            dataBaru2.size,
            dataBaru3.size
        )

        if (jumlah == 0) return

        labels = Array(jumlah) { labelsBaru[it] }
        data1 = FloatArray(jumlah) { dataBaru1[it] }
        data2 = FloatArray(jumlah) { dataBaru2[it] }
        data3 = FloatArray(jumlah) { dataBaru3[it] }

        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Skala kerapatan layar agar ukuran garis dan teks
        // tetap terlihat jelas di semua ukuran HP
        val d = resources.displayMetrics.density

        val left = 26f * d
        val top = 8f * d
        val right = width - 6f * d
        val bottom = height - 18f * d

        if (right <= left || bottom <= top) return
        if (labels.isEmpty()) return

        // Bingkai grafik
        paint.color = Color.parseColor("#4F9D69")
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f * d
        canvas.drawRect(left, top, right, bottom, paint)

        // Garis bantu dan label sumbu Y
        paint.color = Color.parseColor("#E4E8E3")
        paint.strokeWidth = 1f
        paint.textSize = 9f * d
        paint.style = Paint.Style.STROKE

        for (i in 0..4) {
            val y = bottom - (bottom - top) * i / 4f
            canvas.drawLine(left, y, right, y, paint)

            paint.style = Paint.Style.FILL
            paint.color = Color.GRAY
            canvas.drawText("${i * 25}", 2f * d, y + 3f * d, paint)
            paint.style = Paint.Style.STROKE
            paint.color = Color.parseColor("#E4E8E3")
        }

        // Batang grafik
        val groupWidth = (right - left) / labels.size
        val barWidth = groupWidth * 0.17f

        for (i in labels.indices) {
            val center = left + groupWidth * (i + 0.5f)

            val values = floatArrayOf(
                data1[i], data2[i], data3[i]
            )

            val colors = intArrayOf(
                Color.parseColor("#1F5D42"),
                Color.parseColor("#4F9D69"),
                Color.parseColor("#B9DDB5")
            )

            for (j in values.indices) {
                val barLeft = center +
                        (j - 1) * barWidth - barWidth / 2f

                // Nilai dibatasi 0 - 100 agar batang tidak keluar bingkai
                val nilai = values[j].coerceIn(0f, 100f)

                val barHeight = (bottom - top) * (nilai / 100f)

                paint.style = Paint.Style.FILL
                paint.color = colors[j]

                canvas.drawRect(
                    barLeft,
                    bottom - barHeight,
                    barLeft + barWidth,
                    bottom,
                    paint
                )
            }

            paint.color = Color.GRAY
            paint.textSize = 9f * d
            paint.textAlign = Paint.Align.CENTER

            canvas.drawText(
                labels[i],
                center,
                height - 5f * d,
                paint
            )
        }

        paint.textAlign = Paint.Align.LEFT
    }
}
