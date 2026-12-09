package com.mwprod.nkdraw.gallery

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

/**
 * Decodifica la imagen elegida de forma eficiente:
 *  - fuera del hilo principal,
 *  - reduciendo la resolución (inSampleSize + escalado final) a un tamaño apropiado para la pantalla,
 *  - corrigiendo la orientación según los metadatos EXIF.
 * La imagen original nunca se modifica ni se copia a ningún otro lugar.
 */
object ImageLoader {

    private const val MIN_MAX_SIDE = 1280
    private const val MAX_MAX_SIDE = 2560
    private const val MAX_DECODE_ATTEMPTS = 4

    /** Lado máximo recomendado: 1,5× el lado largo de la pantalla, entre 1280 y 2560 px. */
    fun recommendedMaxSide(context: Context): Int {
        val metrics = context.resources.displayMetrics
        val longest = max(metrics.widthPixels, metrics.heightPixels)
        return (longest * 1.5f).toInt().coerceIn(MIN_MAX_SIDE, MAX_MAX_SIDE)
    }

    suspend fun load(context: Context, uri: Uri, maxSidePx: Int): Result<Bitmap> =
        withContext(Dispatchers.IO) {
            try {
                Result.success(decode(context.applicationContext.contentResolver, uri, maxSidePx))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            } catch (e: OutOfMemoryError) {
                Result.failure(e)
            }
        }

    private fun decode(resolver: ContentResolver, uri: Uri, maxSide: Int): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "No se pudo leer el tamaño de la imagen" }

        val orientation = readOrientation(resolver, uri)
        var sampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight, maxSide)

        repeat(MAX_DECODE_ATTEMPTS) {
            try {
                val options = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                    ?: error("No se pudo decodificar la imagen")
                return orient(decoded, orientation, maxSide)
            } catch (e: OutOfMemoryError) {
                sampleSize *= 2 // memoria insuficiente: reintenta con la mitad de resolución
            }
        }
        throw OutOfMemoryError("La imagen es demasiado grande para este teléfono")
    }

    /** Mayor potencia de 2 que mantiene el lado largo decodificado por encima de [maxSide]. */
    internal fun computeSampleSize(width: Int, height: Int, maxSide: Int): Int {
        var sample = 1
        val longest = max(width, height)
        while (longest / (sample * 2) >= maxSide) sample *= 2
        return sample
    }

    private fun readOrientation(resolver: ContentResolver, uri: Uri): Int = try {
        resolver.openInputStream(uri)?.use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } ?: ExifInterface.ORIENTATION_NORMAL
    } catch (_: Exception) {
        ExifInterface.ORIENTATION_NORMAL
    }

    /** Aplica giro/espejo EXIF y el escalado final en una sola pasada. */
    private fun orient(source: Bitmap, orientation: Int, maxSide: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(-90f)
                matrix.postScale(-1f, 1f)
            }
        }
        val longest = max(source.width, source.height)
        if (longest > maxSide) {
            val factor = maxSide.toFloat() / longest
            matrix.postScale(factor, factor)
        }
        if (matrix.isIdentity) return source

        val result = Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        if (result !== source) source.recycle()
        return result
    }
}
