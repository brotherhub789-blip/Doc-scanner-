package com.example.core

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.Typeface
import com.example.data.model.EditorWorkingState
import com.example.data.model.FilterPreset
import com.example.data.model.NormalizedPoint
import java.io.ByteArrayOutputStream
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

object ImageEngine {

    /**
     * Applies a real 4-corner perspective warp using Android Matrix.setPolyToPoly.
     * Corners order: topLeft, topRight, bottomRight, bottomLeft (normalized 0..1).
     */
    fun applyPerspectiveCrop(
        source: Bitmap,
        corners: List<NormalizedPoint>,
        rotationDegrees: Int = 0
    ): Bitmap {
        val working = if (rotationDegrees % 360 != 0) rotateBitmap(source, rotationDegrees.toFloat()) else source
        if (corners.size != 4) return working

        val w = working.width.toFloat()
        val h = working.height.toFloat()
        val tl = corners[0]
        val tr = corners[1]
        val br = corners[2]
        val bl = corners[3]

        val src = floatArrayOf(
            tl.x * w, tl.y * h,
            tr.x * w, tr.y * h,
            br.x * w, br.y * h,
            bl.x * w, bl.y * h
        )

        val topWidth = hypot((tr.x - tl.x) * w, (tr.y - tl.y) * h)
        val bottomWidth = hypot((br.x - bl.x) * w, (br.y - bl.y) * h)
        val leftHeight = hypot((bl.x - tl.x) * w, (bl.y - tl.y) * h)
        val rightHeight = hypot((br.x - tr.x) * w, (br.y - tr.y) * h)

        val outW = max(120, max(topWidth, bottomWidth).roundToInt())
        val outH = max(120, max(leftHeight, rightHeight).roundToInt())

        val dst = floatArrayOf(
            0f, 0f,
            outW.toFloat(), 0f,
            outW.toFloat(), outH.toFloat(),
            0f, outH.toFloat()
        )

        val matrix = Matrix()
        val mapped = matrix.setPolyToPoly(src, 0, dst, 0, 4)
        if (!mapped) return working

        val out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(working, matrix, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        if (working !== source) working.recycle()
        return out
    }

    fun rotateBitmap(source: Bitmap, degrees: Float): Bitmap {
        if (degrees % 360f == 0f) return source
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    fun buildColorMatrix(
        filter: FilterPreset,
        intensity: Float,
        brightness: Float = 0f,
        contrast: Float = 1f,
        saturation: Float = 1f,
        exposure: Float = 0f
    ): ColorMatrix {
        val t = intensity.coerceIn(0f, 1f)
        val filterArray = when (filter) {
            FilterPreset.ORIGINAL -> identityMatrix()
            FilterPreset.CARBON_BLACK -> floatArrayOf(
                1.6f, 0f, 0f, 0f, -85f,
                0f, 1.6f, 0f, 0f, -85f,
                0f, 0f, 1.6f, 0f, -85f,
                0f, 0f, 0f, 1f, 0f
            ).let { mixGray(it, 0.92f) }
            FilterPreset.OCV_BLACK -> floatArrayOf(
                1.95f, 0f, 0f, 0f, -125f,
                0f, 1.95f, 0f, 0f, -125f,
                0f, 0f, 1.95f, 0f, -125f,
                0f, 0f, 0f, 1f, 0f
            ).let { mixGray(it, 1f) }
            FilterPreset.GRAY -> floatArrayOf(
                0.299f, 0.587f, 0.114f, 0f, 8f,
                0.299f, 0.587f, 0.114f, 0f, 8f,
                0.299f, 0.587f, 0.114f, 0f, 8f,
                0f, 0f, 0f, 1f, 0f
            )
            FilterPreset.COLOR_POP -> floatArrayOf(
                1.35f, -0.15f, -0.05f, 0f, -12f,
                -0.1f, 1.32f, -0.1f, 0f, -10f,
                -0.08f, -0.12f, 1.38f, 0f, -8f,
                0f, 0f, 0f, 1f, 0f
            )
            FilterPreset.SOFT_TONE -> floatArrayOf(
                1.08f, 0.04f, 0f, 0f, 12f,
                0.02f, 1.04f, 0.02f, 0f, 8f,
                0f, 0.03f, 0.96f, 0f, 2f,
                0f, 0f, 0f, 1f, 0f
            )
            FilterPreset.OCV_COLOR -> floatArrayOf(
                1.48f, 0f, 0f, 0f, -26f,
                0f, 1.48f, 0f, 0f, -26f,
                0f, 0f, 1.48f, 0f, -22f,
                0f, 0f, 0f, 1f, 0f
            )
            FilterPreset.SHARP_BLACK -> floatArrayOf(
                2.2f, 0f, 0f, 0f, -155f,
                0f, 2.2f, 0f, 0f, -155f,
                0f, 0f, 2.2f, 0f, -155f,
                0f, 0f, 0f, 1f, 0f
            ).let { mixGray(it, 1f) }
            FilterPreset.BW -> floatArrayOf(
                1.5f, 1.5f, 1.5f, 0f, -255f,
                1.5f, 1.5f, 1.5f, 0f, -255f,
                1.5f, 1.5f, 1.5f, 0f, -255f,
                0f, 0f, 0f, 1f, 0f
            )
        }

        val id = identityMatrix()
        val blended = FloatArray(20) { i -> id[i] + (filterArray[i] - id[i]) * t }
        val result = ColorMatrix(blended)

        if (saturation != 1f) {
            val satM = ColorMatrix().apply { setSaturation(saturation.coerceIn(0f, 2f)) }
            result.postConcat(satM)
        }

        val c = contrast.coerceIn(0.4f, 2.0f)
        val b = (brightness * 120f) + (exposure * 90f)
        val translate = 128f * (1f - c) + b
        val bcMatrix = ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, translate,
                0f, c, 0f, 0f, translate,
                0f, 0f, c, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        result.postConcat(bcMatrix)
        return result
    }

    private fun mixGray(contrastArr: FloatArray, grayWeight: Float): FloatArray {
        val m = ColorMatrix()
        m.setSaturation(1f - grayWeight)
        m.postConcat(ColorMatrix(contrastArr))
        return m.array
    }

    private fun identityMatrix(): FloatArray = floatArrayOf(
        1f, 0f, 0f, 0f, 0f,
        0f, 1f, 0f, 0f, 0f,
        0f, 0f, 1f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )

    fun applyFilterPreview(source: Bitmap, filter: FilterPreset, intensity: Float = 1f): Bitmap {
        val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(buildColorMatrix(filter, intensity))
        }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return out
    }

    fun renderThumbnail(path: String, maxSize: Int = 160): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, opts)
        var sample = 1
        while (opts.outWidth / sample > maxSize * 2 || opts.outHeight / sample > maxSize * 2) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = BitmapFactory.decodeFile(path, decodeOpts) ?: return null
        val scale = maxSize.toFloat() / max(bmp.width, bmp.height).coerceAtLeast(1)
        return Bitmap.createScaledBitmap(
            bmp,
            (bmp.width * scale).roundToInt().coerceAtLeast(1),
            (bmp.height * scale).roundToInt().coerceAtLeast(1),
            true
        )
    }

    /**
     * Bakes every edit (rotation, fine angle, flip, color filter, adjustments, color effect tint,
     * doodles/erasers/highlights, shapes, images/signatures, text boxes, stickers, watermark)
     * directly onto an output Android Bitmap.
     */
    fun bakeEdits(source: Bitmap, state: EditorWorkingState): Bitmap {
        val totalAngle = state.rotationDegrees.toFloat() + state.fineAngle
        val rotated = if (totalAngle % 360f != 0f || state.flipH) {
            val m = Matrix().apply {
                if (state.flipH) postScale(-1f, 1f, source.width / 2f, source.height / 2f)
                if (totalAngle % 360f != 0f) postRotate(totalAngle)
            }
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, m, true)
        } else {
            source
        }

        val out = Bitmap.createBitmap(rotated.width, rotated.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.WHITE)

        val basePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(
                buildColorMatrix(
                    filter = state.filter,
                    intensity = state.filterIntensity,
                    brightness = state.brightness,
                    contrast = state.contrast,
                    saturation = state.saturation,
                    exposure = state.exposure
                )
            )
        }
        canvas.drawBitmap(rotated, 0f, 0f, basePaint)

        val w = out.width.toFloat()
        val h = out.height.toFloat()
        val minDim = kotlin.math.min(w, h)

        // Color effect overlay
        if (state.colorEffectTint != null && state.colorEffectAlpha > 0f) {
            val tintPaint = Paint().apply {
                color = state.colorEffectTint
                alpha = (state.colorEffectAlpha.coerceIn(0f, 0.8f) * 255).toInt()
            }
            canvas.drawRect(0f, 0f, w, h, tintPaint)
        }

        // Strokes: doodles, erasers (white/color brush), highlights
        state.strokes.forEach { stroke ->
            if (stroke.points.size < 2) return@forEach
            val path = Path().apply {
                moveTo(stroke.points[0].x * w, stroke.points[0].y * h)
                for (i in 1 until stroke.points.size) {
                    lineTo(stroke.points[i].x * w, stroke.points[i].y * h)
                }
            }
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = if (stroke.isHighlight) Paint.Cap.SQUARE else Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                strokeWidth = stroke.strokeWidth * (minDim / 400f)
                color = if (stroke.isEraser) Color.WHITE else stroke.colorArgb
                alpha = (stroke.alpha.coerceIn(0.05f, 1f) * 255).toInt()
            }
            canvas.drawPath(path, p)
        }

        // Shapes
        state.shapes.forEach { shape ->
            val cx = shape.x * w
            val cy = shape.y * h
            val rw = shape.width * w / 2f
            val rh = shape.height * h / 2f
            val rect = RectF(cx - rw, cy - rh, cx + rw, cy + rh)
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = shape.colorArgb
                style = if (shape.filled) Paint.Style.FILL else Paint.Style.STROKE
                strokeWidth = shape.strokeWidth * (minDim / 450f)
            }
            when (shape.shapeType) {
                "CIRCLE" -> canvas.drawOval(rect, sp)
                "LINE" -> canvas.drawLine(rect.left, rect.centerY(), rect.right, rect.centerY(), sp)
                "ARROW" -> {
                    canvas.drawLine(rect.left, rect.centerY(), rect.right, rect.centerY(), sp)
                    val head = minDim * 0.03f
                    canvas.drawLine(rect.right, rect.centerY(), rect.right - head, rect.centerY() - head, sp)
                    canvas.drawLine(rect.right, rect.centerY(), rect.right - head, rect.centerY() + head, sp)
                }
                else -> canvas.drawRect(rect, sp)
            }
        }

        // Image & signature overlays
        state.images.forEach { img ->
            val overlayBmp = BitmapFactory.decodeFile(img.imagePath) ?: return@forEach
            val targetW = (w * img.scale).coerceAtLeast(36f)
            val aspect = overlayBmp.height.toFloat() / overlayBmp.width.coerceAtLeast(1)
            val targetH = targetW * aspect
            val cx = img.x * w
            val cy = img.y * h

            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(img.rotation)
            canvas.scale(if (img.flipH) -1f else 1f, if (img.flipV) -1f else 1f)
            val dest = RectF(-targetW / 2f, -targetH / 2f, targetW / 2f, targetH / 2f)
            val ip = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = (img.opacity.coerceIn(0.05f, 1f) * 255).toInt()
            }
            canvas.drawBitmap(overlayBmp, null, dest, ip)
            canvas.restore()
            overlayBmp.recycle()
        }

        // Text overlays
        state.texts.forEach { t ->
            val cx = t.x * w
            val cy = t.y * h
            val fontSize = (minDim * 0.058f) * t.scale
            val typeface = when (t.fontFamily) {
                "Serif" -> Typeface.SERIF
                "Mono" -> Typeface.MONOSPACE
                "Bold" -> Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                else -> Typeface.SANS_SERIF
            }
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = t.colorArgb
                textSize = fontSize
                this.typeface = typeface
                letterSpacing = t.letterSpacing
                alpha = (t.opacity.coerceIn(0.05f, 1f) * 255).toInt()
                textAlign = when (t.align) {
                    0 -> Paint.Align.LEFT
                    2 -> Paint.Align.RIGHT
                    else -> Paint.Align.CENTER
                }
                if (t.hasShadow) {
                    setShadowLayer(6f, 2f, 3f, Color.argb(140, 0, 0, 0))
                }
            }

            val lines = t.text.split("\n")
            val lineHeight = fontSize * 1.25f
            val maxLineW = lines.maxOfOrNull { tp.measureText(it) } ?: 0f
            val totalH = lineHeight * lines.size

            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(t.rotation)
            canvas.scale(if (t.flipH) -1f else 1f, if (t.flipV) -1f else 1f)
            if (Color.alpha(t.bgColorArgb) > 0) {
                val padX = fontSize * 0.4f
                val padY = fontSize * 0.2f
                val bgRect = RectF(-maxLineW / 2f - padX, -totalH / 2f - padY, maxLineW / 2f + padX, totalH / 2f + padY)
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = t.bgColorArgb }
                canvas.drawRoundRect(bgRect, 12f, 12f, bgPaint)
            }
            val startY = -totalH / 2f + fontSize * 0.9f
            lines.forEachIndexed { idx, line ->
                val xOff = when (t.align) {
                    0 -> -maxLineW / 2f
                    2 -> maxLineW / 2f
                    else -> 0f
                }
                canvas.drawText(line, xOff, startY + idx * lineHeight, tp)
            }
            canvas.restore()
        }

        // Stickers / Emoji badges
        state.stickers.forEach { st ->
            val cx = st.x * w
            val cy = st.y * h
            val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = (minDim * 0.11f) * st.scale
                textAlign = Paint.Align.CENTER
                if (st.tintArgb != null) colorFilter = PorterDuffColorFilter(st.tintArgb, PorterDuff.Mode.SRC_IN)
            }
            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(st.rotation)
            val fm = sp.fontMetrics
            val baseline = -(fm.ascent + fm.descent) / 2f
            canvas.drawText(st.symbol, 0f, baseline, sp)
            canvas.restore()
        }

        // Watermark
        if (state.watermark.enabled && state.watermark.text.isNotBlank()) {
            val wm = state.watermark
            val wp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = wm.colorArgb
                alpha = (wm.opacity.coerceIn(0.05f, 0.8f) * 255).toInt()
                textSize = wm.fontSize * (minDim / 500f)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.save()
            canvas.translate(w / 2f, h / 2f)
            canvas.rotate(wm.angle)
            val stepY = wp.textSize * 3.8f
            val stepX = wp.measureText(wm.text) * 1.45f
            for (y in -2..2) {
                for (x in -1..1) {
                    canvas.drawText(wm.text, x * stepX, y * stepY, wp)
                }
            }
            canvas.restore()
        }

        if (rotated !== source) rotated.recycle()
        return out
    }

    fun estimateCompressedBytes(paths: List<String>, quality: Int, highCompression: Boolean): Long {
        if (paths.isEmpty()) return 0L
        var total = 0L
        val q = if (highCompression) (quality * 0.58f).roundToInt().coerceIn(15, 70) else quality.coerceIn(20, 100)
        paths.forEach { path ->
            val opts = BitmapFactory.Options().apply {
                inSampleSize = if (highCompression) 2 else 1
            }
            val bmp = BitmapFactory.decodeFile(path, opts) ?: return@forEach
            val baos = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, q, baos)
            total += baos.size().toLong()
            bmp.recycle()
        }
        return total
    }

    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> String.format("%.2f KB", bytes / 1024.0)
            else -> String.format("%.2f MB", bytes / (1024.0 * 1024.0))
        }
    }
}
