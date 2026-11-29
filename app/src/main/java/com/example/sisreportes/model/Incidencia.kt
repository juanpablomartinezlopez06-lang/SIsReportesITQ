package com.example.sisreportes.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.PropertyName

/**
 * Modelo de datos para representar una Incidencia en Cloud Firestore.
 */
data class Incidencia(
    @get:PropertyName("id") @set:PropertyName("id") @field:PropertyName("id") var id: String = "",
    @get:PropertyName("titulo") @set:PropertyName("titulo") @field:PropertyName("titulo") var titulo: String = "",
    @get:PropertyName("descripcion") @set:PropertyName("descripcion") @field:PropertyName("descripcion") var descripcion: String = "",
    @get:PropertyName("edificio") @set:PropertyName("edificio") @field:PropertyName("edificio") var edificio: String = "",
    @get:PropertyName("campus") @set:PropertyName("campus") @field:PropertyName("campus") var campus: String = "Campus Centro",
    @get:PropertyName("distancia_aprox_metros") @set:PropertyName("distancia_aprox_metros") @field:PropertyName("distancia_aprox_metros") var distanciaAproxMetros: Int = 0,
    @get:PropertyName("ubicacion") @set:PropertyName("ubicacion") @field:PropertyName("ubicacion") var ubicacion: GeoPoint? = null,
    @get:PropertyName("fotos") @set:PropertyName("fotos") @field:PropertyName("fotos") var fotos: List<String> = emptyList(),
    @get:PropertyName("estatus") @set:PropertyName("estatus") @field:PropertyName("estatus") var estatus: String = ESTATUS_PENDIENTE,
    @get:PropertyName("usuario_id") @set:PropertyName("usuario_id") @field:PropertyName("usuario_id") var usuarioId: String = "",
    @get:PropertyName("timestamp") @set:PropertyName("timestamp") @field:PropertyName("timestamp") var timestamp: Any? = null,
    @get:PropertyName("prioridad") @set:PropertyName("prioridad") @field:PropertyName("prioridad") var prioridad: String = PRIORIDAD_MEDIA,
    @get:PropertyName("foto_resolucion") @set:PropertyName("foto_resolucion") @field:PropertyName("foto_resolucion") var fotoResolucion: String = "",
    @get:PropertyName("respuesta_resolucion") @set:PropertyName("respuesta_resolucion") @field:PropertyName("respuesta_resolucion") var respuestaResolucion: String = "",
    @get:PropertyName("motivo_eliminacion") @set:PropertyName("motivo_eliminacion") @field:PropertyName("motivo_eliminacion") var motivoEliminacion: String = "",
    @get:PropertyName("eliminado_por_admin") @set:PropertyName("eliminado_por_admin") @field:PropertyName("eliminado_por_admin") var eliminadoPorAdmin: Boolean = false
) {
    fun getTimestampLong(): Long {
        return when (val t = timestamp) {
            is Long -> t
            is Timestamp -> t.toDate().time
            is Number -> t.toLong()
            else -> System.currentTimeMillis()
        }
    }

    fun getMensajeDistancia(): String {
        return "El reporte fue hecho aprox a $distanciaAproxMetros metros del $edificio"
    }

    companion object {
        // Estatus de la incidencia
        const val ESTATUS_PENDIENTE = "Pendiente"
        const val ESTATUS_EN_PROCESO = "En proceso"
        const val ESTATUS_RESUELTO = "Resuelto"
        const val ESTATUS_ELIMINADO = "Eliminado por Administración"

        // Prioridades
        const val PRIORIDAD_BAJA = "Baja"
        const val PRIORIDAD_MEDIA = "Media"
        const val PRIORIDAD_ALTA = "Alta"
    }
}
