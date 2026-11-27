package com.duoc.pizzeriaapp

import com.duoc.pizzeriaapp.modelo.Cliente
import com.duoc.pizzeriaapp.modelo.LineaPedido
import com.duoc.pizzeriaapp.modelo.Pedido
import com.duoc.pizzeriaapp.modelo.PizzaPepperoni
import com.duoc.pizzeriaapp.modelo.Repartidor
import com.duoc.pizzeriaapp.util.formatearMonto
import com.duoc.pizzeriaapp.util.formatearTelefono
import java.time.LocalDate

fun crearPedidoDemo(): Pedido {
    val producto = PizzaPepperoni()
    val cliente = Cliente(
        "Ana",
        formatearTelefono("569876543210") ?: "",
        "ana@mail.co.uk",
        "Providencia",
        null
    )
    return Pedido(
        1,
        cliente,
        mutableListOf(LineaPedido(producto, 4)),
        Repartidor("Carlos Muñoz", "911111111", "Providencia"),
        LocalDate.of(2026, 11, 8)
    )
}

fun describirPedido(pedido: Pedido): String {
    val lineas = pedido.lineas.joinToString(", ") { "${it.cantidad} x ${it.producto.nombre}" }
    val total = formatearMonto(pedido.calcularTotal().totalPedido)
    return "${pedido.cliente.nombre}: $lineas · $total"
}
