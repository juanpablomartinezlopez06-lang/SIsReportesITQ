package com.example.sisreportes.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.ImageView
import com.example.sisreportes.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.URL

object ImageUtils {

    /**
     * Convierte una Uri de imagen a una cadena Base64 comprimida en formato JPEG para guardarla gratis en Firestore.
     */
    fun uriToBase64(context: Context, uri: Uri, maxDimen: Int = 600, quality: Int = 70): String? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream) ?: return null
            inputStream?.close()

            // Escalar la imagen a un tamaño óptimo para Firestore
            val width = originalBitmap.width
            val height = originalBitmap.height
            val bitmapRatio = width.toFloat() / height.toFloat()

            val targetWidth: Int
            val targetHeight: Int
            if (width > height) {
                targetWidth = maxDimen
                targetHeight = (maxDimen / bitmapRatio).toInt()
            } else {
                targetHeight = maxDimen
                targetWidth = (maxDimen * bitmapRatio).toInt()
            }

            val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, targetWidth, targetHeight, true)

            val outputStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
            val byteArray = outputStream.toByteArray()

            Base64.encodeToString(byteArray, Base64.NO_WRAP)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Carga una imagen en un ImageView procesando cadenas Base64 guardadas en Firestore o URLs.
     */
    fun cargarImagen(imageView: ImageView, fuente: String?) {
        if (fuente.isNullOrEmpty()) {
            imageView.setImageResource(R.drawable.ic_launcher_background)
            return
        }

        // Si es una cadena Base64 guardada en Firestore
        if (!fuente.startsWith("http://") && !fuente.startsWith("https://")) {
            try {
                val decodedBytes = Base64.decode(fuente, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap)
                    return
                }
            } catch (e: Exception) {
                // Fallback a URL en caso de error
            }
        }

        // Si es una URL HTTP
        imageView.tag = fuente
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val inputStream = URL(fuente).openStream()
                val bitmap = BitmapFactory.decodeStream(inputStream)
                withContext(Dispatchers.Main) {
                    if (imageView.tag == fuente) {
                        imageView.setImageBitmap(bitmap)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    if (imageView.tag == fuente) {
                        imageView.setImageResource(R.drawable.ic_launcher_background)
                    }
                }
            }
        }
    }
}
