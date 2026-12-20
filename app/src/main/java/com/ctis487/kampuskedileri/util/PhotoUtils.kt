package com.ctis487.kampuskedileri.util

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.LruCache
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

/**
 * Kedi fotoğrafları: kameradan veya galeriden gelen görseli küçültüp
 * uygulamanın kendi klasörüne (files/cat_photos) kaydeder. Cat.photoPath bu dosyanın yoludur.
 * Glide/Picasso kullanmadan liste ve detayda göstermek için decodeSampled() kullanılır.
 */
object PhotoUtils {

    private const val MAX_SIZE = 1024

    private val cache = object : LruCache<String, Bitmap>(
        ((Runtime.getRuntime().maxMemory() / 1024) / 16).toInt()
    ) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    private fun photosDir(context: Context): File =
        File(context.filesDir, "cat_photos").apply { mkdirs() }

    /** Kamera uygulamasının fotoğrafı yazacağı geçici dosya (FileProvider "captures" yolu). */
    fun newCaptureFile(context: Context): File {
        val dir = File(context.cacheDir, "captures").apply { mkdirs() }
        return File.createTempFile("capture_", ".jpg", dir)
    }

    /**
     * Verilen görseli (kamera dosyası veya galeri Uri'si) küçültür, EXIF dönüşünü düzeltir,
     * JPEG olarak kaydeder ve dosya yolunu döndürür. Başarısızsa null.
     * Arka plan thread'inde çağrılmalı.
     */
    fun saveScaled(context: Context, source: Uri): String? {
        val resolver = context.contentResolver

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            ?: return null
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIZE) sample *= 2

        val decoded = resolver.openInputStream(source)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null

        val rotation = readRotation(resolver, source)
        val bitmap = if (rotation != 0f) {
            val matrix = Matrix().apply { postRotate(rotation) }
            val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            if (rotated !== decoded) decoded.recycle()
            rotated
        } else {
            decoded
        }

        val out = File(photosDir(context), "cat_${System.currentTimeMillis()}.jpg")
        FileOutputStream(out).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        bitmap.recycle()
        return out.absolutePath
    }

    private fun readRotation(resolver: ContentResolver, uri: Uri): Float = try {
        resolver.openInputStream(uri)?.use { stream ->
            when (ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
    } catch (e: Exception) {
        0f
    }

    /**
     * Dosyayı en fazla ~reqSize piksellik boyutta okur (bellek dostu), önbelleğe alır.
     * Dosya yoksa veya bozuksa null döner.
     */
    fun decodeSampled(path: String, reqSize: Int): Bitmap? {
        val key = "$path@$reqSize"
        cache.get(key)?.let { return it }

        if (!File(path).exists()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= reqSize) sample *= 2

        val bitmap = BitmapFactory.decodeFile(
            path,
            BitmapFactory.Options().apply { inSampleSize = sample }
        ) ?: return null
        cache.put(key, bitmap)
        return bitmap
    }
}
