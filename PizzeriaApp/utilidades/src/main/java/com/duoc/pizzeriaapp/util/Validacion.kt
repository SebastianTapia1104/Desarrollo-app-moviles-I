package com.duoc.pizzeriaapp.util

/**
 * El correo se normaliza a minúsculas antes de validarlo.
 * La parte local no admite punto al inicio, al final ni dos puntos seguidos.
 * El dominio admite subdominios y exige un punto antes de la extensión.
 */
private val PATRON_CORREO = Regex(
    "^[a-z0-9]+(?:[._%+-][a-z0-9]+)*@[a-z0-9]+(?:-[a-z0-9]+)*(?:\\.[a-z0-9]+(?:-[a-z0-9]+)*)+$"
)

fun normalizarCorreo(entrada: String): String = entrada.trim().lowercase()

fun esCorreoValido(entrada: String): Boolean = PATRON_CORREO.matches(normalizarCorreo(entrada))

fun errorDeRegistro(nombre: String, correo: String, telefono: String, zona: String, cantidadTexto: String): String? {
    if (nombre.trim().isEmpty()) {
        return "Ingresa el nombre del cliente."
    }
    if (!esCorreoValido(correo)) {
        return "Correo inválido. Usa nombre@dominio.com, sin puntos al borde ni dos puntos seguidos."
    }
    if (formatearTelefono(telefono) == null) {
        return "El teléfono necesita 12 dígitos, incluido el código de país."
    }
    val zonas = setOf("providencia", "nunoa", "santiago")
    if (normalizarZona(zona) !in zonas) {
        return "La zona debe ser Providencia, Nunoa o Santiago."
    }
    val cantidad = cantidadTexto.trim().toIntOrNull()
    if (cantidad == null || cantidad !in CANTIDAD_MINIMA_PRODUCTOS..CANTIDAD_MAXIMA_PRODUCTOS) {
        return "La cantidad debe ser un entero entre $CANTIDAD_MINIMA_PRODUCTOS y $CANTIDAD_MAXIMA_PRODUCTOS."
    }
    return null
}

fun formatearTelefono(entrada: String?): String? {
    val digitos = entrada?.filter { it.isDigit() } ?: ""
    if (digitos.length != 12) {
        return null
    }
    val pais = digitos.substring(0, 2)
    val area = digitos.substring(2, 5)
    val central = digitos.substring(5, 8)
    val numero = digitos.substring(8)
    return "+$pais ($area) $central-$numero"
}
