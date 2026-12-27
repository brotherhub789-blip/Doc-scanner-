package com.example.core

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.model.DocExportOptions
import com.example.data.model.PageEntity
import com.example.data.model.PdfSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.min
import kotlin.math.roundToInt

object PdfExporter {

    private fun exportsDir(context: Context): File = File(context.filesDir, "exports").apply { mkdirs() }

    private fun safeFileName(raw: String, ext: String): String {
        val clean = raw.replace(Regex("[^a-zA-Z0-9._\\- ]"), "_").trim().ifBlank { "Document" }
        return if (clean.endsWith(".$ext", ignoreCase = true)) clean else "$clean.$ext"
    }

    suspend fun generatePdf(
        context: Context,
        pages: List<PageEntity>,
        options: DocExportOptions,
        pdfSettings: PdfSettings,
        ocrFallbackText: String = ""
    ): File = withContext(Dispatchers.IO) {
        val outFile = File(exportsDir(context), safeFileName(options.fileName, "pdf"))
        val document = PdfDocument()

        val pageWidth = 595 // A4 points @ 72dpi
        val pageHeight = 842
        val total = pages.size.coerceAtLeast(1)

        val quality = if (options.highCompression) {
            (options.compressionQuality * 0.6f).roundToInt().coerceIn(22, 68)
        } else {
            options.compressionQuality.coerceIn(30, 100)
        }

        pages.forEachIndexed { idx, pageEntity ->
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, idx + 1).create()
            val pdfPage = document.startPage(pageInfo)
            val canvas = pdfPage.canvas

            // PDF Background color
            canvas.drawColor(pdfSettings.pdfBackgroundColor)

            val mLeft = if (pdfSettings.enableMargin) pdfSettings.marginLeft.toFloat() else 0f
            val mRight = if (pdfSettings.enableMargin) pdfSettings.marginRight.toFloat() else 0f
            val mTop = if (pdfSettings.enableMargin) pdfSettings.marginTop.toFloat() else 0f
            val mBottom = if (pdfSettings.enableMargin) pdfSettings.marginBottom.toFloat() else 0f

            val headerReserve = if (pdfSettings.enableHeaderFooter && pdfSettings.headerText.isNotBlank()) 22f else 0f
            val footerReserve = if (pdfSettings.enableHeaderFooter && (pdfSettings.showPageNumber || pdfSettings.footerText.isNotBlank())) 24f else 0f

            val availRect = RectF(
                mLeft,
                mTop + headerReserve,
                pageWidth - mRight,
                pageHeight - mBottom - footerReserve
            )

            val rawBmp = decodeCompressedBitmap(pageEntity.renderedImagePath, quality, options.highCompression)
            if (rawBmp != null) {
                val scale = min(
                    availRect.width() / rawBmp.width.coerceAtLeast(1),
                    availRect.height() / rawBmp.height.coerceAtLeast(1)
                )
                val dw = rawBmp.width * scale
                val dh = rawBmp.height * scale
                val dx = availRect.left + (availRect.width() - dw) / 2f
                val dy = availRect.top + (availRect.height() - dh) / 2f
                val dest = RectF(dx, dy, dx + dw, dy + dh)
                canvas.drawBitmap(rawBmp, null, dest, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                rawBmp.recycle()
            }

            // Invisible/subtle searchable OCR layer metadata text if enabled
            val ocrText = pageEntity.ocrText.ifBlank { if (idx == 0) ocrFallbackText else "" }
            if (options.searchableOcr && ocrText.isNotBlank()) {
                val ocrPaint = Paint().apply {
                    color = Color.argb(1, 0, 0, 0)
                    textSize = 6f
                }
                ocrText.lines().take(25).forEachIndexed { lineIdx, line ->
                    canvas.drawText(line.take(90), mLeft + 4f, mTop + 10f + lineIdx * 8f, ocrPaint)
                }
            }

            // Header & Footer + Page numbers
            val showOnThisPage = pdfSettings.showOnFirstPage || idx > 0
            if (pdfSettings.enableHeaderFooter) {
                val hfPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.DKGRAY
                    textSize = pdfSettings.pageNumberTextSize.toFloat().coerceIn(8f, 22f)
                }
                if (pdfSettings.headerText.isNotBlank()) {
                    hfPaint.textAlign = Paint.Align.CENTER
                    canvas.drawText(pdfSettings.headerText, pageWidth / 2f, mTop + 14f, hfPaint)
                }
                if (pdfSettings.footerText.isNotBlank()) {
                    hfPaint.textAlign = Paint.Align.LEFT
                    canvas.drawText(pdfSettings.footerText, mLeft, pageHeight - mBottom - 6f, hfPaint)
                }
                if (pdfSettings.showPageNumber && showOnThisPage) {
                    val label = formatPageNumber(pdfSettings.pageNumberFormat, idx + 1, total, pdfSettings.numberingStyle)
                    hfPaint.textAlign = if (pdfSettings.footerText.isNotBlank()) Paint.Align.RIGHT else Paint.Align.CENTER
                    val x = if (pdfSettings.footerText.isNotBlank()) pageWidth - mRight else pageWidth / 2f
                    canvas.drawText(label, x, pageHeight - mBottom - 6f, hfPaint)
                }
            }

            document.finishPage(pdfPage)
        }

        FileOutputStream(outFile).use { document.writeTo(it) }
        document.close()
        outFile
    }

    private fun formatPageNumber(format: String, current: Int, total: Int, style: String): String {
        val currentStr = when {
            style.startsWith("i") -> toRoman(current).lowercase()
            style.startsWith("I") -> toRoman(current)
            else -> current.toString()
        }
        val totalStr = when {
            style.startsWith("i") -> toRoman(total).lowercase()
            style.startsWith("I") -> toRoman(total)
            else -> total.toString()
        }
        return format
            .replace("{current_page}", currentStr)
            .replace("{total_count}", totalStr)
    }

    private fun toRoman(num: Int): String {
        val vals = intArrayOf(100, 90, 50, 40, 10, 9, 5, 4, 1)
        val syms = arrayOf("C", "XC", "L", "XL", "X", "IX", "V", "IV", "I")
        var n = num.coerceIn(1, 399)
        val sb = StringBuilder()
        for (i in vals.indices) {
            while (n >= vals[i]) {
                n -= vals[i]
                sb.append(syms[i])
            }
        }
        return sb.toString()
    }

    suspend fun generateJpg(
        context: Context,
        pages: List<PageEntity>,
        options: DocExportOptions
    ): File = withContext(Dispatchers.IO) {
        val quality = if (options.highCompression) {
            (options.compressionQuality * 0.6f).roundToInt().coerceIn(22, 68)
        } else {
            options.compressionQuality.coerceIn(30, 100)
        }

        val outFile = File(exportsDir(context), safeFileName(options.fileName, "jpg"))
        if (options.createLongImage && pages.size > 1) {
            val bitmaps = pages.mapNotNull { decodeCompressedBitmap(it.renderedImagePath, quality, options.highCompression) }
            val maxW = bitmaps.maxOfOrNull { it.width } ?: 800
            val totalH = bitmaps.sumOf { it.height + 16 }
            val longBmp = Bitmap.createBitmap(maxW, totalH.coerceAtLeast(100), Bitmap.Config.ARGB_8888)
            val c = Canvas(longBmp)
            c.drawColor(Color.WHITE)
            var y = 0f
            bitmaps.forEach { b ->
                c.drawBitmap(b, (maxW - b.width) / 2f, y, null)
                y += b.height + 16f
                b.recycle()
            }
            FileOutputStream(outFile).use { longBmp.compress(Bitmap.CompressFormat.JPEG, quality, it) }
            longBmp.recycle()
        } else {
            val first = pages.firstOrNull()?.let {
                decodeCompressedBitmap(it.renderedImagePath, quality, options.highCompression)
            }
            if (first != null) {
                FileOutputStream(outFile).use { first.compress(Bitmap.CompressFormat.JPEG, quality, it) }
                first.recycle()
            }
        }
        outFile
    }

    suspend fun generateZip(
        context: Context,
        pages: List<PageEntity>,
        options: DocExportOptions
    ): File = withContext(Dispatchers.IO) {
        val outFile = File(exportsDir(context), safeFileName(options.fileName, "zip"))
        ZipOutputStream(FileOutputStream(outFile)).use { zos ->
            pages.forEachIndexed { idx, p ->
                val f = File(p.renderedImagePath)
                if (f.exists()) {
                    zos.putNextEntry(ZipEntry("page_${idx + 1}.jpg"))
                    FileInputStream(f).use { it.copyTo(zos) }
                    zos.closeEntry()
                }
            }
        }
        outFile
    }

    private fun decodeCompressedBitmap(path: String, quality: Int, highCompression: Boolean): Bitmap? {
        val opts = BitmapFactory.Options().apply { inSampleSize = if (highCompression) 2 else 1 }
        val bmp = BitmapFactory.decodeFile(path, opts) ?: return null
        val baos = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        val bytes = baos.toByteArray()
        bmp.recycle()
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    fun getShareUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun shareFile(context: Context, file: File, mimeType: String) {
        val uri = getShareUri(context, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Document"))
    }

    fun openFile(context: Context, file: File, mimeType: String) {
        val uri = getShareUri(context, file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, "Open with")) }
    }

    fun sendEmail(context: Context, file: File, subject: String, mimeType: String) {
        val uri = getShareUri(context, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, "Send to Email")) }
    }

    fun printDocument(
        context: Context,
        jobName: String,
        pdfFile: File,
        copies: Int,
        isColor: Boolean,
        isLandscape: Boolean
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(jobName)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                runCatching {
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(destination?.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                }.onFailure {
                    callback?.onWriteFailed(it.message)
                }
            }
        }
        val attrs = PrintAttributes.Builder()
            .setColorMode(if (isColor) PrintAttributes.COLOR_MODE_COLOR else PrintAttributes.COLOR_MODE_MONOCHROME)
            .setMediaSize(
                if (isLandscape) PrintAttributes.MediaSize.ISO_A4.asLandscape()
                else PrintAttributes.MediaSize.ISO_A4.asPortrait()
            )
            .build()
        printManager.print("$jobName (x$copies)", adapter, attrs)
    }

    suspend fun copyToUri(context: Context, sourceFile: File, targetUri: Uri): Boolean =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openOutputStream(targetUri)?.use { out ->
                    FileInputStream(sourceFile).use { it.copyTo(out) }
                }
                true
            }.getOrDefault(false)
        }
}
