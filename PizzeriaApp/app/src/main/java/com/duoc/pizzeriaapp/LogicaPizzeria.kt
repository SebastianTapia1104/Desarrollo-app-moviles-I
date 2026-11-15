package com.duoc.pizzeriaapp

import com.duoc.pizzeriaapp.modelo.Cliente
import com.duoc.pizzeriaapp.modelo.LineaPedido
import com.duoc.pizzeriaapp.modelo.Pedido
import com.duoc.pizzeriaapp.modelo.PizzaPepperoni
import com.duoc.pizzeriaapp.modelo.Repartidor
import com.duoc.pizzeriaapp.util.FIN_PROMOCION
import com.duoc.pizzeriaapp.util.INICIO_PROMOCION
import com.duoc.pizzeriaapp.util.formatearMonto
import com.duoc.pizzeriaapp.util.formatearTelefono
import java.time.LocalDate

fun resumenLogicaImportada(): String {
    val producto = PizzaPepperoni()
    val cliente = Cliente(
        "Ana",
        formatearTelefono("569876543210") ?: "",
        "ana@mail.co.uk",
        "Providencia",
        null
    )
    val pedido = Pedido(
        1,
        cliente,
        mutableListOf(LineaPedido(producto, 4)),
        Repartidor("Carlos Muñoz", "911111111", "Providencia"),
        LocalDate.of(2026, 11, 8)
    )
    val (nombre, correo, telefono) = cliente
    val totales = pedido.calcularTotal()
    return """
        Cliente: $nombre
        Correo: $correo
        Teléfono: $telefono
        Producto: ${producto.detallarProducto()}
        Promoción: $INICIO_PROMOCION a $FIN_PROMOCION
        Total de 4 Pepperoni: ${formatearMonto(totales.totalPedido)}
    """.trimIndent()
}
