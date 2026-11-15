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
