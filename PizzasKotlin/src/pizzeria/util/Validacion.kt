package pizzeria.util

import java.time.LocalDate
import java.time.format.DateTimeParseException

private val PATRON_CORREO = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

fun leerCorreo(): String {
    while (true) {
        println("Ingrese el correo electrónico (nombre@dominio.com):")
        val entrada = readlnOrNull()?.trim()?.lowercase() ?: ""
        if (PATRON_CORREO.matches(entrada)) {
            return entrada
        }
        println("Correo inválido. Use el formato nombre@dominio.com.")
    }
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

fun leerTelefono(): String {
    while (true) {
        println("Ingrese el teléfono con 12 dígitos, incluido el código de país:")
        val formateado = formatearTelefono(readlnOrNull())
        if (formateado != null) {
            return formateado
        }
        println("Teléfono inválido. El formato esperado es +XX (XXX) XXX-XXXX.")
    }
}

fun leerFecha(): LocalDate {
    while (true) {
        println("Ingrese la fecha del pedido (aaaa-mm-dd):")
        val texto = readlnOrNull()?.trim() ?: ""
        try {
            return LocalDate.parse(texto)
        } catch (error: DateTimeParseException) {
            println("Fecha inválida (${error.message}). Use el formato aaaa-mm-dd.")
        }
    }
}

fun leerEntero(mensaje: String, minimo: Int, maximo: Int = Int.MAX_VALUE): Int {
    while (true) {
        println(mensaje)
        val entrada = readlnOrNull()?.trim()
        if (entrada.isNullOrEmpty()) {
            println("Ingrese un número entero.")
            continue
        }
        try {
            val valor = entrada.toInt()
            val dentroDelRango = valor in minimo..maximo
            if (!dentroDelRango) {
                val limite = if (maximo == Int.MAX_VALUE) {
                    "mayor o igual que $minimo"
                } else {
                    "entre $minimo y $maximo"
                }
                println("Ingrese un número $limite.")
                continue
            }
            return valor
        } catch (error: NumberFormatException) {
            println("El dato no es un número entero (${error.message}).")
        }
    }
}

fun leerTextoObligatorio(mensaje: String): String {
    while (true) {
        println(mensaje)
        val entrada = readlnOrNull()?.trim()
        if (!entrada.isNullOrBlank()) {
            return entrada
        }
        println("El dato no puede estar vacío. Corrija la entrada.")
    }
}
