package com.depositpact.data.report

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.graphics.withTranslation
import java.io.Closeable
import java.io.OutputStream

/** Puts text and pictures on A4 pages from top to bottom, and starts a new page when one is full. */
class PdfWriter(private val footer: String) : Closeable {
    private val document = PdfDocument()
    private var page: PdfDocument.Page? = null
    private var pageNumber = 0
    private var y = 0f

    val contentWidth = PAGE_WIDTH - 2 * MARGIN

    fun text(text: String, size: Float = 11f, bold: Boolean = false, color: Int = Color.BLACK, gapAfter: Float = 4f) {
        val layout = layout(text, size, bold, color, contentWidth)
        ensureSpace(layout.height.toFloat())
        draw(layout, MARGIN)
        y += layout.height + gapAfter
    }

    /** A label on the left and a value on the right half of the page. */
    fun row(label: String, value: String, bold: Boolean = false) {
        val half = (contentWidth - GAP) / 2
        val left = layout(label, 11f, bold, Color.BLACK, half)
        val right = layout(value, 11f, bold, Color.BLACK, half)
        val height = maxOf(left.height, right.height)
        ensureSpace(height.toFloat())
        draw(left, MARGIN)
        draw(right, MARGIN + half + GAP)
        y += height + 4f
    }

    class Picture(val bitmap: Bitmap?, val caption: String, val warning: Boolean = false)

    /** Two pictures next to each other. Heading, pictures and captions stay on one page. */
    fun pictures(heading: String, left: Picture, right: Picture) {
        val half = (contentWidth - GAP) / 2
        val title = layout(heading, 12f, true, Color.BLACK, contentWidth)
        val captions = listOf(left, right).map {
            layout(it.caption, 8f, false, if (it.warning) WARNING else Color.DKGRAY, half)
        }
        ensureSpace(title.height + PICTURE_HEIGHT + captions.maxOf { it.height } + 20f)
        draw(title, MARGIN)
        y += title.height + 4f
        listOf(left, right).forEachIndexed { index, picture ->
            val x = (MARGIN + index * (half + GAP)).toFloat()
            picture.bitmap?.let { drawFitted(it, x, half.toFloat()) }
        }
        y += PICTURE_HEIGHT + 4f
        captions.forEachIndexed { index, caption -> draw(caption, MARGIN + index * (half + GAP)) }
        y += captions.maxOf { it.height } + 12f
    }

    fun gap(height: Float = 10f) {
        y += height
    }

    fun writeTo(output: OutputStream) {
        finishPage()
        document.writeTo(output)
    }

    override fun close() {
        finishPage()
        document.close()
    }

    private fun drawFitted(bitmap: Bitmap, x: Float, width: Float) {
        val scale = minOf(width / bitmap.width, PICTURE_HEIGHT / bitmap.height)
        val target = RectF(x, y, x + bitmap.width * scale, y + bitmap.height * scale)
        canvas().drawBitmap(bitmap, null, target, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun layout(text: String, size: Float, bold: Boolean, color: Int, width: Int): StaticLayout {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .build()
    }

    private fun draw(layout: StaticLayout, x: Number) {
        canvas().withTranslation(x.toFloat(), y) { layout.draw(this) }
    }

    private fun canvas(): Canvas = (page ?: startPage()).canvas

    private fun ensureSpace(height: Float) {
        if (page != null && y + height > BOTTOM) finishPage()
        if (page == null) startPage()
    }

    private fun startPage(): PdfDocument.Page {
        pageNumber++
        y = MARGIN.toFloat()
        return document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            .also { page = it }
    }

    private fun finishPage() {
        val current = page ?: return
        y = BOTTOM + 10f
        draw(layout("$footer  |  $pageNumber", 8f, false, Color.DKGRAY, contentWidth), MARGIN)
        document.finishPage(current)
        page = null
    }

    private companion object {
        // A4 in points, 1/72 inch.
        const val PAGE_WIDTH = 595
        const val PAGE_HEIGHT = 842
        const val MARGIN = 40
        const val BOTTOM = 780f
        const val GAP = 16
        const val PICTURE_HEIGHT = 270f
        val WARNING = Color.rgb(183, 28, 28)
    }
}
