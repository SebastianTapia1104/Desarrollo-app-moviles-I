package com.duoc.pizzeriaapp.modelo

import java.time.LocalDate
import com.duoc.pizzeriaapp.servicio.calcularTotalesPedido
import com.duoc.pizzeriaapp.util.Dinero

class TotalesPedido(
    val subtotal: Dinero,
    val descuentoCantidad: Dinero,
    val descuentoPromocion: Dinero,
    val impuestos: Dinero,
    val totalPedido: Dinero
) {
    val descuento: Dinero = descuentoCantidad + descuentoPromocion
}

class Pedido(
    val id: Int,
    val cliente: Cliente,
    val lineas: MutableList<LineaPedido>,
    val repartidor: Repartidor,
    val fecha: LocalDate
) {
    var estado: EstadoPedido = EstadoPedido.EN_PREPARACION
        private set

    val ingredientesDistintos: Set<String>
        get() = lineas.flatMap { it.producto.ingredientesRequeridos() }.toSet()

    fun calcularTotal(): TotalesPedido = calcularTotalesPedido(lineas, fecha)

    operator fun plus(otro: Pedido): Pedido {
        val combinadas = mutableListOf<LineaPedido>()
        for (linea in lineas + otro.lineas) {
            val indice = combinadas.indexOfFirst { it.producto == linea.producto }
            if (indice >= 0) {
                val previa = combinadas[indice]
                combinadas[indice] = LineaPedido(previa.producto, previa.cantidad + linea.cantidad)
            } else {
                combinadas.add(LineaPedido(linea.producto, linea.cantidad))
            }
        }
        return Pedido(id, cliente, combinadas, repartidor, fecha)
    }

    fun copiarConId(nuevoId: Int): Pedido {
        return Pedido(nuevoId, cliente, lineas.toMutableList(), repartidor, fecha)
    }

    operator fun component1(): Cliente = cliente

    operator fun component2(): List<Producto> = lineas.map { it.producto }

    operator fun component3(): Dinero = calcularTotal().totalPedido

    fun cambiarEstado(nuevoEstado: EstadoPedido): String {
        return when (estado) {
            EstadoPedido.EN_PREPARACION -> {
                if (nuevoEstado == EstadoPedido.LISTO) {
                    estado = nuevoEstado
                    "El pedido $id cambió a ${estado.texto}."
                } else {
                    "Transición no permitida. Desde ${estado.texto} solo puede pasar a ${EstadoPedido.LISTO.texto}."
                }
            }
            EstadoPedido.LISTO -> {
                if (nuevoEstado == EstadoPedido.EN_CAMINO) {
                    estado = nuevoEstado
                    "El pedido $id cambió a ${estado.texto}."
                } else {
                    "Transición no permitida. Desde ${estado.texto} solo puede pasar a ${EstadoPedido.EN_CAMINO.texto}."
                }
            }
            EstadoPedido.EN_CAMINO -> {
                "El pedido ya está ${estado.texto} y no admite otro cambio."
            }
        }
    }
}

class LineaPedido(
    val producto: Producto,
    val cantidad: Int
)
