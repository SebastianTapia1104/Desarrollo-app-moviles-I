package pizzeria.util

fun formatearTelefono(entrada: String?): String {
    val sinSimbolos = entrada
        ?.trim()
        ?.replace(" ", "")
        ?.replace("-", "")
        ?.replace("(", "")
        ?.replace(")", "")
        ?: ""
    val esNumerico = sinSimbolos.isNotEmpty() && sinSimbolos.toLongOrNull() != null
    val largoValido = sinSimbolos.length in 8..12
    if (!esNumerico || !largoValido) {
        return TELEFONO_PREDETERMINADO
    }
    return if (sinSimbolos.length == 9) {
        val inicio = sinSimbolos.substring(0, 1)
        val medio = sinSimbolos.substring(1, 5)
        val fin = sinSimbolos.substring(5)
        "($inicio) $medio-$fin"
    } else {
        sinSimbolos
    }
}

fun formatearCorreo(entrada: String?): String {
    val texto = entrada?.trim()?.replace(" ", "")?.lowercase() ?: ""
    val arroba = texto.indexOf("@")
    if (arroba <= 0 || arroba == texto.length - 1) {
        return CORREO_PREDETERMINADO
    }
    val dominio = texto.substring(arroba + 1)
    val punto = dominio.indexOf(".")
    val valido = punto > 0 && punto < dominio.length - 1 && !texto.contains("..")
    return if (valido) texto else CORREO_PREDETERMINADO
}

fun leerEntero(mensaje: String, minimo: Int): Int {
    while (true) {
        println(mensaje)
        val entrada = readlnOrNull()
        try {
            val texto = entrada?.trim() ?: throw IllegalArgumentException("Entrada nula")
            val valor = texto.toInt()
            if (valor < minimo) {
                throw IllegalArgumentException("Valor no permitido")
            }
            return valor
        } catch (error: Exception) {
            println("Dato inválido (${error.message}). Ingrese un número entero mayor o igual que $minimo.")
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
