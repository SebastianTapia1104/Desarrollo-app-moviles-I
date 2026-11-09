package pizzeria.servicio

import java.time.LocalDate
import pizzeria.inventario.Inventario
import pizzeria.modelo.LineaPedido
import pizzeria.modelo.TotalesPedido
import pizzeria.util.CANTIDAD_MINIMA_DESCUENTO
import pizzeria.util.FIN_PROMOCION
import pizzeria.util.INGREDIENTES_POR_PIZZA
import pizzeria.util.INICIO_PROMOCION
import pizzeria.util.PORCENTAJE_DESCUENTO
import pizzeria.util.PORCENTAJE_IVA
import pizzeria.util.PORCENTAJE_PROMOCION

fun calcularTotalesPedido(lineas: List<LineaPedido>, fecha: LocalDate): TotalesPedido {
    val subtotal = lineas.sumOf { it.producto.precio * it.cantidad.toDouble() }
    val cantidadPizzas = lineas.sumOf { it.cantidad }
    val descuentoCantidad = if (cantidadPizzas > CANTIDAD_MINIMA_DESCUENTO) {
        subtotal * PORCENTAJE_DESCUENTO
    } else {
        0.0
    }
    val enPromocion = fecha in INICIO_PROMOCION..FIN_PROMOCION
    val descuentoPromocion = if (enPromocion) {
        lineas.filter { it.producto.esPromocionable() }
            .sumOf { it.producto.precio * it.cantidad.toDouble() * PORCENTAJE_PROMOCION }
    } else {
        0.0
    }
    val base = subtotal - descuentoCantidad - descuentoPromocion
    val impuestos = base * PORCENTAJE_IVA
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
