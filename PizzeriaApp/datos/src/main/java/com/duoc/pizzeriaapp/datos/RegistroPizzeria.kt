package com.duoc.pizzeriaapp.datos

import com.duoc.pizzeriaapp.crearPedidoDemo
import com.duoc.pizzeriaapp.inventario.Inventario
import com.duoc.pizzeriaapp.modelo.Cliente
import com.duoc.pizzeriaapp.modelo.LineaPedido
import com.duoc.pizzeriaapp.modelo.Pedido
import com.duoc.pizzeriaapp.modelo.PizzaCuatroQuesos
import com.duoc.pizzeriaapp.modelo.PizzaHawaiana
import com.duoc.pizzeriaapp.modelo.PizzaPepperoni
import com.duoc.pizzeriaapp.modelo.Producto
import com.duoc.pizzeriaapp.modelo.Repartidor
import com.duoc.pizzeriaapp.servicio.actualizarInventarioParaLote
import com.duoc.pizzeriaapp.servicio.mensajeIngredientesFaltantes
import com.duoc.pizzeriaapp.util.CARGA_MAXIMA_REPARTIDOR
import com.duoc.pizzeriaapp.util.errorDeRegistro
import com.duoc.pizzeriaapp.util.formatearTelefono
import com.duoc.pizzeriaapp.util.normalizarCorreo
import com.duoc.pizzeriaapp.util.normalizarZona
import java.time.LocalDate

data class ResumenSistema(
    val totalClientes: Int,
    val totalPedidos: Int,
    val ultimoCliente: String,
    val clientes: List<String>,
    val productos: List<String>,
    val pedidos: List<String>,
    val stock: String
)

data class ResultadoRegistro(
    val aceptado: Boolean,
    val mensaje: String
)

class RegistroPizzeria {
    val catalogo: List<Producto> = listOf(PizzaPepperoni(), PizzaCuatroQuesos(), PizzaHawaiana())
    private val clientes = mutableListOf<Cliente>()
    private val pedidos = mutableListOf<Pedido>()
    private var siguienteId = 1
    private val inventario = Inventario(
        mapOf(
            "masa" to 20,
            "salsa" to 20,
            "queso" to 20,
            "pepperoni" to 10,
            "jamon" to 4,
            "pina" to 4
        )
    )
    private val repartidores = listOf(
        Repartidor("Carlos Muñoz", "911111111", "Providencia"),
        Repartidor("Diego Soto", "944444444", "Providencia"),
        Repartidor("Ana Rojas", "922222222", "Nunoa"),
        Repartidor("Luis Pérez", "933333333", "Santiago")
    )

    fun cargarDemostracion() {
        if (pedidos.isNotEmpty()) {
            return
        }
        val pedido = crearPedidoDemo()
        clientes.add(pedido.cliente)
        pedidos.add(pedido)
        siguienteId = pedido.id + 1
        actualizarInventarioParaLote(inventario, pedido.lineas)
    }

    fun registrar(
        nombre: String,
        correo: String,
        telefono: String,
        zona: String,
        indiceProducto: Int,
        cantidadTexto: String
    ): ResultadoRegistro {
        val error = errorDeRegistro(nombre, correo, telefono, zona, cantidadTexto)
        if (error != null) {
            return ResultadoRegistro(false, error)
        }
        val producto = catalogo.getOrNull(indiceProducto)
            ?: return ResultadoRegistro(false, "Elige una pizza del catálogo.")
        val cantidad = cantidadTexto.trim().toInt()
        val zonaNormalizada = zonas.find { normalizarZona(it) == normalizarZona(zona) } ?: zona
        val clienteIngresado = Cliente(
            nombre.trim(),
            formatearTelefono(telefono) ?: "",
            normalizarCorreo(correo),
            zonaNormalizada,
            null
        )
        val repartidor = repartidores
            .filter { normalizarZona(it.zona) == normalizarZona(zonaNormalizada) && it.disponible }
            .filter { it.carga(pedidos) < CARGA_MAXIMA_REPARTIDOR }
            .minByOrNull { it.carga(pedidos) }
            ?: return ResultadoRegistro(
                false,
                "No hay repartidores disponibles en $zonaNormalizada. El cliente no quedó registrado."
            )
        val lineas = listOf(LineaPedido(producto, cantidad))
        val faltantes = actualizarInventarioParaLote(inventario, lineas)
        if (faltantes.isNotEmpty()) {
            return ResultadoRegistro(false, mensajeIngredientesFaltantes(faltantes))
        }
        val cliente = clientes.find { it == clienteIngresado } ?: clienteIngresado.also { clientes.add(it) }
        val pedido = Pedido(siguienteId, cliente, lineas.toMutableList(), repartidor, LocalDate.now())
        siguienteId += 1
        pedidos.add(pedido)
        val aviso = if (cliente === clienteIngresado) {
            "Pedido ${pedido.id} registrado para ${cliente.nombre}."
        } else {
            "Pedido ${pedido.id} registrado. ${cliente.nombre} ya estaba en el sistema y no se duplica."
        }
        return ResultadoRegistro(true, aviso)
    }

    fun resumen(): ResumenSistema {
        return ResumenSistema(
            totalClientes = clientes.size,
            totalPedidos = pedidos.size,
            ultimoCliente = pedidos.lastOrNull()?.cliente?.nombre ?: "Sin clientes",
            clientes = clientes.map { "${it.nombre} · ${it.correo} · ${it.zona}" },
            productos = catalogo.map { it.detallarProducto() },
            pedidos = pedidos.map { com.duoc.pizzeriaapp.describirPedido(it) },
            stock = inventario.descripcion()
        )
    }

    companion object {
        val zonas: List<String> = listOf("Providencia", "Nunoa", "Santiago")
    }
}
