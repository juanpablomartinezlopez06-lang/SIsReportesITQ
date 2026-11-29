package com.example.sisreportes.utils

import android.content.Context
import android.location.Location
import java.util.Locale

object LocationUtils {

    private const val PREFS_NAME = "fixitq_settings"
    private const val KEY_PERMITIR_FUERA = "permitir_fuera_campus"

    fun esModoPruebasFueraCampus(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_PERMITIR_FUERA, false)
    }

    fun setModoPruebasFueraCampus(context: Context, habilitado: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_PERMITIR_FUERA, habilitado).apply()
    }

    /**
     * Calcula la distancia en metros entre una posición y el centro del campus ITQ.
     */
    fun calcularDistanciaAlCampus(latitud: Double, longitud: Double): Float {
        val resultados = FloatArray(1)
        Location.distanceBetween(
            latitud,
            longitud,
            Constants.CAMPUS_ITQ_LAT,
            Constants.CAMPUS_ITQ_LNG,
            resultados
        )
        return resultados[0]
    }

    /**
     * Evalúa si la ubicación dada está dentro del radio permitido del campus ITQ o si el modo pruebas fuera del campus está activo.
     */
    fun estaDentroDelCampus(context: Context, latitud: Double, longitud: Double): Boolean {
        if (esModoPruebasFueraCampus(context)) {
            return true
        }
        val distancia = calcularDistanciaAlCampus(latitud, longitud)
        return distancia <= Constants.CAMPUS_RADIO_METROS
    }

    fun estaDentroDelCampus(latitud: Double, longitud: Double): Boolean {
        val distancia = calcularDistanciaAlCampus(latitud, longitud)
        return distancia <= Constants.CAMPUS_RADIO_METROS
    }

    /**
     * Genera un mensaje informativo sobre la ubicación del usuario con respecto al ITQ.
     */
    fun obtenerMensajeUbicacion(context: Context, latitud: Double, longitud: Double): String {
        if (esModoPruebasFueraCampus(context)) {
            return "✅ Ubicación aprobada (Modo de reportes fuera de la escuela activo)"
        }
        val distancia = calcularDistanciaAlCampus(latitud, longitud)
        return if (distancia <= Constants.CAMPUS_RADIO_METROS) {
            val distTexto = if (distancia < 1000) "${distancia.toInt()} m" else "${String.format(Locale.getDefault(), "%.2f", distancia / 1000.0)} km"
            "✅ Ubicación validada: Dentro del Campus ITQ ($distTexto del centro)"
        } else {
            val km = String.format(Locale.getDefault(), "%.2f", distancia / 1000.0)
            "❌ Ubicación fuera del Campus ITQ ($km km del centro)"
        }
    }

    fun obtenerMensajeUbicacion(latitud: Double, longitud: Double): String {
        val distancia = calcularDistanciaAlCampus(latitud, longitud)
        return if (distancia <= Constants.CAMPUS_RADIO_METROS) {
            val distTexto = if (distancia < 1000) "${distancia.toInt()} m" else "${String.format(Locale.getDefault(), "%.2f", distancia / 1000.0)} km"
            "✅ Ubicación validada: Dentro del Campus ITQ ($distTexto del centro)"
        } else {
            val km = String.format(Locale.getDefault(), "%.2f", distancia / 1000.0)
            "❌ Ubicación fuera del Campus ITQ ($km km del centro)"
        }
    }
}
