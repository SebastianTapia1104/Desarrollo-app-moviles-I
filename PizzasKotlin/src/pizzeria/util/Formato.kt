package pizzeria.util

import java.util.Locale

fun formatearMonto(monto: Double): String {
    return String.format(Locale.US, "%.2f", monto)
}

fun normalizarZona(zona: String): String {
    return zona.trim().lowercase().replace("ñ", "n")
}
