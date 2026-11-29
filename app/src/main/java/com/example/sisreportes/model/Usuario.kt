package com.example.sisreportes.model

import com.google.firebase.firestore.PropertyName

/**
 * Modelo de datos para representar un Usuario en Cloud Firestore.
 */
data class Usuario(
    @get:PropertyName("uid") @set:PropertyName("uid") @field:PropertyName("uid") var uid: String = "",
    @get:PropertyName("nombre") @set:PropertyName("nombre") @field:PropertyName("nombre") var nombre: String = "",
    @get:PropertyName("apellidos") @set:PropertyName("apellidos") @field:PropertyName("apellidos") var apellidos: String = "",
    @get:PropertyName("numero_control") @set:PropertyName("numero_control") @field:PropertyName("numero_control") var numeroControl: String = "",
    @get:PropertyName("cambio_carrera") @set:PropertyName("cambio_carrera") @field:PropertyName("cambio_carrera") var cambioCarrera: Boolean = false,
    @get:PropertyName("area_docente") @set:PropertyName("area_docente") @field:PropertyName("area_docente") var areaDocente: String = "",
    @get:PropertyName("correo") @set:PropertyName("correo") @field:PropertyName("correo") var correo: String = "",
    @get:PropertyName("nip") @set:PropertyName("nip") @field:PropertyName("nip") var nip: String = "",
    @get:PropertyName("rol") @set:PropertyName("rol") @field:PropertyName("rol") var rol: String = ROL_ALUMNO,
    @get:PropertyName("fecha_registro") @set:PropertyName("fecha_registro") @field:PropertyName("fecha_registro") var fechaRegistro: Long = System.currentTimeMillis()
) {
    fun getNombreCompleto(): String {
        val completo = "$nombre $apellidos".trim()
        return if (completo.isNotEmpty()) completo else nombre
    }

    companion object {
        const val ROL_ALUMNO = "alumno"
        const val ROL_DOCENTE = "docente"
        const val ROL_ADMIN = "admin"
        const val ROL_MANTENIMIENTO = "mantenimiento"
    }
}
