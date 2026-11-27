package com.duoc.pizzeriaapp.util

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Monto en centavos enteros.
 * Los porcentajes se aplican con BigDecimal y redondeo HALF_UP al centavo más cercano,
 * para que descuentos, impuestos y totales no dependan de la precisión de Double.
 */
class Dinero(val centavos: Long) {
    operator fun plus(otro: Dinero): Dinero = Dinero(centavos + otro.centavos)

    operator fun minus(otro: Dinero): Dinero = Dinero(centavos - otro.centavos)

    operator fun times(cantidad: Int): Dinero = Dinero(centavos * cantidad)

    fun porcentaje(fraccion: Double): Dinero {
        val redondeado = BigDecimal.valueOf(centavos)
            .multiply(BigDecimal.valueOf(fraccion))
            .setScale(0, RoundingMode.HALF_UP)
        return Dinero(redondeado.longValueExact())
    }

    fun esCero(): Boolean = centavos == 0L
}

fun pesos(pesosEnteros: Long): Dinero = Dinero(pesosEnteros * 100)

fun formatearMonto(monto: Dinero): String {
    val absoluto = kotlin.math.abs(monto.centavos)
    val signo = if (monto.centavos < 0) "-" else ""
    val decimal = (absoluto % 100).toString().padStart(2, '0')
    return "$signo${absoluto / 100}.$decimal"
}

fun normalizarZona(zona: String): String {
    return zona.trim().lowercase().replace("ñ", "n")
}
