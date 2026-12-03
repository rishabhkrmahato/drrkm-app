package dev.pages.drrkm.app.util

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.File
import java.io.FileOutputStream

object QrCodeHelper {

    fun generateMatrixBitmap(content: String, sizePx: Int = 720): Bitmap {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 2,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val width = matrix.width
        val height = matrix.height
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                pixels[offset + x] = if (matrix.get(x, y)) Color.BLACK else Color.WHITE
            }
        }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        return bitmap
    }

    fun createBrandedCardBitmap(url: String, title: String): Bitmap {
        val cardWidth = 1080
        val cardHeight = 1320
        val qrSize = 820

        val card = Bitmap.createBitmap(cardWidth, cardHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(card)
        canvas.drawColor(Color.WHITE)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 52f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText("DR.RKM", cardWidth / 2f, 118f, brandPaint)
        canvas.drawText(title, cardWidth / 2f, 174f, titlePaint)

        val qrBitmap = generateMatrixBitmap(url, qrSize)
        val left = (cardWidth - qrBitmap.width) / 2f
        val top = 228f
        val bitmapPaint = Paint().apply { isFilterBitmap = false }
        canvas.drawBitmap(qrBitmap, left, top, bitmapPaint)
        qrBitmap.recycle()

        val displayUrl = url.removePrefix("https://")
        val urlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0891B2")
            textSize = 36f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        while (urlPaint.measureText(displayUrl) > cardWidth - 120f && urlPaint.textSize > 20f) {
            urlPaint.textSize -= 2f
        }
        canvas.drawText(displayUrl, cardWidth / 2f, 1170f, urlPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Geek x Dr. \u00B7 @rishabhkrm", cardWidth / 2f, 1236f, footerPaint)

        return card
    }

    fun shareQrPng(context: Context, url: String, title: String): Result<Unit> = runCatching {
        val qrDir = File(context.cacheDir, "qr").apply { mkdirs() }
        val safeName = sanitizeSlug(url.removePrefix("https://"))
        val outFile = File(qrDir, "DRRKM_$safeName.png")

        val card = createBrandedCardBitmap(url, title)
        try {
            FileOutputStream(outFile).use { stream ->
                card.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
        } finally {
            card.recycle()
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$title \u2014 $url")
            clipData = ClipData.newRawUri("DR.RKM QR Code", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Share QR Code").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun saveQrPng(context: Context, url: String, title: String): Result<String> = runCatching {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            shareQrPng(context, url, title).getOrThrow()
            return@runCatching "Opened share sheet to save PNG"
        }

        val safeName = sanitizeSlug(url.removePrefix("https://"))
        val fileName = "DRRKM_${safeName}_${System.currentTimeMillis() / 1000}.png"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/DR.RKM")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Unable to save image to gallery")

        val card = createBrandedCardBitmap(url, title)
        try {
            resolver.openOutputStream(uri)?.use { out ->
                card.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: error("Unable to open gallery stream")

            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            "Saved to Pictures/DR.RKM"
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        } finally {
            card.recycle()
        }
    }

    private fun sanitizeSlug(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_-]"), "_").trim('_')
        return cleaned.take(40).ifBlank { "hub" }
    }
}