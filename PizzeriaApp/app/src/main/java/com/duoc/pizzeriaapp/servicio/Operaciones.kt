package com.duoc.pizzeriaapp.servicio

import java.time.LocalDate
import com.duoc.pizzeriaapp.inventario.Inventario
import com.duoc.pizzeriaapp.modelo.LineaPedido
import com.duoc.pizzeriaapp.modelo.TotalesPedido
import com.duoc.pizzeriaapp.util.CANTIDAD_MINIMA_DESCUENTO
import com.duoc.pizzeriaapp.util.FIN_PROMOCION
import com.duoc.pizzeriaapp.util.INGREDIENTES_POR_PIZZA
import com.duoc.pizzeriaapp.util.INICIO_PROMOCION
import com.duoc.pizzeriaapp.util.PORCENTAJE_DESCUENTO
import com.duoc.pizzeriaapp.util.PORCENTAJE_IVA
import com.duoc.pizzeriaapp.util.PORCENTAJE_PROMOCION
import com.duoc.pizzeriaapp.util.pesos

fun calcularTotalesPedido(lineas: List<LineaPedido>, fecha: LocalDate): TotalesPedido {
    val subtotal = lineas.fold(pesos(0)) { acumulado, linea ->
        acumulado + (linea.producto.precio * linea.cantidad)
    }
    val cantidadPizzas = lineas.sumOf { it.cantidad }
    val descuentoCantidad = if (cantidadPizzas > CANTIDAD_MINIMA_DESCUENTO) {
        subtotal.porcentaje(PORCENTAJE_DESCUENTO)
    } else {
        pesos(0)
    }
    val enPromocion = fecha in INICIO_PROMOCION..FIN_PROMOCION
    val basePromocion = if (enPromocion) {
        lineas.filter { it.producto.esPromocionable() }
            .fold(pesos(0)) { acumulado, linea -> acumulado + (linea.producto.precio * linea.cantidad) }
    } else {
        pesos(0)
    }
    val descuentoPromocion = basePromocion.porcentaje(PORCENTAJE_PROMOCION)
    val base = subtotal - descuentoCantidad - descuentoPromocion
    val impuestos = base.porcentaje(PORCENTAJE_IVA)
    val totalPedido = base + impuestos
    return TotalesPedido(subtotal, descuentoCantidad, descuentoPromocion, impuestos, totalPedido)
}

fun actualizarInventarioParaLote(inventario: Inventario, lineas: List<LineaPedido>): List<String> {
    val necesarios = mutableMapOf<String, Int>()
    for (linea in lineas) {
        for (ingrediente in linea.producto.ingredientesRequeridos()) {
            val cantidadNecesaria = INGREDIENTES_POR_PIZZA * linea.cantidad
            val acumulado = necesarios[ingrediente] ?: 0
            necesarios[ingrediente] = acumulado + cantidadNecesaria
        }
    }

    val faltantes = mutableListOf<String>()
    for ((ingrediente, cantidadNecesaria) in necesarios) {
        val disponible = inventario.disponible(ingrediente)
        if (disponible < cantidadNecesaria) {
            faltantes.add("$ingrediente (hay $disponible, se necesitan $cantidadNecesaria)")
        }
    }

    when {
        faltantes.isEmpty() -> inventario.descontar(necesarios)
    }
    return faltantes
}

fun mensajeIngredientesFaltantes(faltantes: List<String>): String {
    val detalle = faltantes.joinToString(", ")
    return """
Faltan ingredientes: $detalle
Pasos para reabastecer:
1. Verificar el proveedor del ingrediente faltante.
2. Registrar la compra en bodega.
3. Usar la opción 3 del menú para sumar la cantidad al inventario.
El pedido no fue aceptado y el inventario no cambió.
    """.trimIndent()
}
