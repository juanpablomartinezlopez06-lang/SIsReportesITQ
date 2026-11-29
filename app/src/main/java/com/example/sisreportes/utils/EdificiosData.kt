package com.example.sisreportes.utils

/**
 * Información de los edificios y áreas del ITQ Campus Centro según el croquis oficial.
 */
data class EdificioInfo(
    val nombre: String,
    val latitud: Double,
    val longitud: Double,
    val categoria: String
)

object EdificiosData {

    val LISTA_EDIFICIOS = listOf(
        // Áreas y Servicios (9)
        EdificioInfo("Estacionamiento Estudiantes", 20.5960, -100.4060, "Áreas y Servicios"),
        EdificioInfo("Posgrado", 20.5957, -100.4058, "Áreas y Servicios"),
        EdificioInfo("Alberca", 20.5944, -100.4061, "Áreas y Servicios"),
        EdificioInfo("Gimnasio Auditorio", 20.5932, -100.4055, "Áreas y Servicios"),
        EdificioInfo("Plaza Cívica", 20.5942, -100.4051, "Áreas y Servicios"),
        EdificioInfo("Cafetería", 20.5939, -100.4051, "Áreas y Servicios"),
        EdificioInfo("Dirección", 20.5936, -100.4049, "Áreas y Servicios"),
        EdificioInfo("Servicios Escolares", 20.5934, -100.4048, "Áreas y Servicios"),
        EdificioInfo("Centro Información", 20.5933, -100.4043, "Áreas y Servicios"),

        // Laboratorios (7)
        EdificioInfo("Lab. Cómputo", 20.5948, -100.4063, "Laboratorios"),
        EdificioInfo("Lab. Electrónica", 20.5947, -100.4059, "Laboratorios"),
        EdificioInfo("Lab. Ing. Industrial", 20.5955, -100.4054, "Laboratorios"),
        EdificioInfo("Lab. Eléctrica", 20.5951, -100.4047, "Laboratorios"),
        EdificioInfo("Lab. Mecánica", 20.5949, -100.4045, "Laboratorios"),
        EdificioInfo("Lab. Redes", 20.5937, -100.4050, "Laboratorios"),
        EdificioInfo("Lab. Química", 20.5938, -100.4043, "Laboratorios"),

        // Edificios identificados por letra (12)
        EdificioInfo("Edificio A", 20.5942, -100.4042, "Edificios por Letra"),
        EdificioInfo("Edificio B", 20.5941, -100.4045, "Edificios por Letra"),
        EdificioInfo("Edificio C", 20.5943, -100.4046, "Edificios por Letra"),
        EdificioInfo("Edificio D", 20.5939, -100.4049, "Edificios por Letra"),
        EdificioInfo("Edificio E", 20.5946, -100.4048, "Edificios por Letra"),
        EdificioInfo("Edificio F", 20.5941, -100.4050, "Edificios por Letra"),
        EdificioInfo("Edificio G", 20.5944, -100.4051, "Edificios por Letra"),
        EdificioInfo("Edificio H", 20.5946, -100.4052, "Edificios por Letra"),
        EdificioInfo("Edificio I", 20.5948, -100.4055, "Edificios por Letra"),
        EdificioInfo("Edificio J", 20.5940, -100.4058, "Edificios por Letra"),
        EdificioInfo("Edificio K", 20.5958, -100.4061, "Edificios por Letra"),
        EdificioInfo("Edificio X", 20.5956, -100.4059, "Edificios por Letra")
    )

    fun obtenerNombresEdificios(): List<String> {
        return LISTA_EDIFICIOS.map { it.nombre }
    }

    fun buscarEdificio(nombre: String): EdificioInfo? {
        return LISTA_EDIFICIOS.firstOrNull { it.nombre.equals(nombre.trim(), ignoreCase = true) }
    }
}
