package com.example.qpiqueapp.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.oned.Code128Writer
import java.io.File
import java.io.FileOutputStream
import java.text.Normalizer
import java.util.Locale

/**
 * Genera y guarda el código de barras Code 128 de un producto.
 * El código sigue el mismo formato que el frontend web: QP + id con seis dígitos.
 */
object CodigoBarras {

    private const val PREFIJO_CODIGO = "QP"
    private const val ANCHO_BARRA = 900
    private const val ALTO_BARRA = 300
    private const val MARGEN_BARRA = 48
    private const val PADDING = 28
    private const val ALTO_NOMBRE = 64
    private const val ALTO_TEXTO = 64
    private const val COLOR_TINTA = 0xFF111111.toInt()

    /** Código estable para un producto: QP + id con seis dígitos. Ej.: 12 -> QP000012. */
    fun codigoProducto(id: Int): String {
        if (id <= 0) return ""
        return PREFIJO_CODIGO + String.format(Locale.US, "%06d", id)
    }

    /** Extrae el id de producto desde un código QP000012. */
    fun idDesdeCodigo(codigo: String): Int? {
        val valor = codigo.trim().uppercase(Locale.US)
        if (!valor.startsWith(PREFIJO_CODIGO)) return null
        val id = valor.removePrefix(PREFIJO_CODIGO).toIntOrNull() ?: return null
        return if (id > 0) id else null
    }

    /**
     * Crea la imagen del código de barras con el valor debajo y, opcionalmente,
     * el nombre del producto arriba (igual que la descarga del frontend web).
     */
    fun generarImagen(codigo: String, nombre: String? = null): Bitmap? {
        if (codigo.isBlank()) return null

        val barra = try {
            val matriz = Code128Writer().encode(
                codigo,
                BarcodeFormat.CODE_128,
                ANCHO_BARRA,
                ALTO_BARRA,
                mapOf(EncodeHintType.MARGIN to MARGEN_BARRA)
            )
            val ancho = matriz.width
            val alto = matriz.height
            val pixeles = IntArray(ancho * alto)
            for (y in 0 until alto) {
                val fila = y * ancho
                for (x in 0 until ancho) {
                    pixeles[fila + x] = if (matriz.get(x, y)) Color.BLACK else Color.WHITE
                }
            }
            Bitmap.createBitmap(pixeles, ancho, alto, Bitmap.Config.ARGB_8888)
        } catch (e: Exception) {
            return null
        }

        val nombreLimpio = nombre?.trim().orEmpty()
        val seccionNombre = if (nombreLimpio.isEmpty()) 0 else ALTO_NOMBRE
        val ancho = maxOf(barra.width + PADDING * 2, 640)
        val alto = PADDING + seccionNombre + barra.height + ALTO_TEXTO + PADDING
        val imagen = Bitmap.createBitmap(ancho, alto, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(imagen)
        canvas.drawColor(Color.WHITE)

        var y = PADDING.toFloat()
        if (nombreLimpio.isNotEmpty()) {
            val paintNombre = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_TINTA
                textSize = 40f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(nombreLimpio, ancho / 2f, y + 40f, paintNombre)
            y += seccionNombre
        }

        canvas.drawBitmap(barra, (ancho - barra.width) / 2f, y, null)
        y += barra.height

        val paintCodigo = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TINTA
            textSize = 40f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(codigo, ancho / 2f, y + 46f, paintCodigo)

        barra.recycle()
        return imagen
    }

    /** Nombre de archivo equivalente al del frontend: codigo-barras-<nombre>-<codigo>.png */
    fun nombreArchivo(nombre: String?, codigo: String): String {
        val base = Normalizer.normalize(nombre.orEmpty(), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .replace(Regex("[^a-zA-Z0-9-_]+"), "-")
            .trim('-')
            .lowercase(Locale.US)
            .ifBlank { "producto" }
        return "codigo-barras-$base-$codigo.png"
    }

    /** Guarda la imagen en la galería del dispositivo (carpeta Pictures/Qpique). */
    fun guardarEnGaleria(context: Context, imagen: Bitmap, nombreArchivo: String): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            guardarConMediaStore(context, imagen, nombreArchivo)
        } else {
            guardarLegacy(context, imagen, nombreArchivo)
        }
    }

    private fun guardarConMediaStore(context: Context, imagen: Bitmap, nombreArchivo: String): Boolean {
        val resolver = context.contentResolver
        val valores = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, nombreArchivo)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Qpique")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, valores) ?: return false

        return try {
            val guardado = resolver.openOutputStream(uri)?.use { salida ->
                imagen.compress(Bitmap.CompressFormat.PNG, 100, salida)
            } ?: false

            if (!guardado) {
                resolver.delete(uri, null, null)
                return false
            }

            valores.clear()
            valores.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, valores, null, null)
            true
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            false
        }
    }

    @Suppress("DEPRECATION")
    private fun guardarLegacy(context: Context, imagen: Bitmap, nombreArchivo: String): Boolean {
        val carpeta = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            "Qpique"
        )
        if (!carpeta.exists() && !carpeta.mkdirs()) return false

        val archivo = File(carpeta, nombreArchivo)
        return try {
            FileOutputStream(archivo).use { salida ->
                if (!imagen.compress(Bitmap.CompressFormat.PNG, 100, salida)) return false
            }
            MediaScannerConnection.scanFile(
                context,
                arrayOf(archivo.absolutePath),
                arrayOf("image/png"),
                null
            )
            true
        } catch (e: Exception) {
            false
        }
    }
}
