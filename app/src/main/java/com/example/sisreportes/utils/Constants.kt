package com.example.sisreportes.utils

object Constants {
    const val DOMINIO_INSTITUCIONAL = "@itq.edu.mx"

    // Coordenadas centrales exactas del Instituto Tecnológico de Querétaro (ITQ Campus Centro)
    const val CAMPUS_ITQ_LAT = 20.594361
    const val CAMPUS_ITQ_LNG = -100.405241

    // Radio de 240 metros (Diámetro total de 480 metros) con margen de tolerancia por desviación GPS
    const val CAMPUS_RADIO_METROS = 240.0

    // Credenciales fijas y NIP para el acceso exclusivo de Administración / Mantenimiento
    const val ADMIN_EMAIL_FIJO = "solucionesITQ@itq.edu.mx"
    const val ADMIN_NIP_FIJO = "0003"
    const val ADMIN_PASSWORD_FIJA = "solucionesITQ0003!"

    // Nombres de colecciones de Firestore
    const val COLECCION_USUARIOS = "usuarios"
    const val COLECCION_INCIDENCIAS = "incidencias"
}
