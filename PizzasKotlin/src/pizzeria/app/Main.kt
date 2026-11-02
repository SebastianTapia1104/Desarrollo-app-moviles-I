package pizzeria.app

import pizzeria.inventario.Inventario
import pizzeria.modelo.Cliente
import pizzeria.modelo.LineaPedido
import pizzeria.modelo.Pedido
import pizzeria.modelo.Producto
import pizzeria.modelo.Repartidor
import pizzeria.servicio.actualizarInventarioParaLote
import pizzeria.servicio.mensajeIngredientesFaltantes
import pizzeria.util.CAPACIDAD_PEDIDOS
import pizzeria.util.CORREO_PREDETERMINADO
import pizzeria.util.ESTADO_EN_CAMINO
import pizzeria.util.ESTADO_LISTO
import pizzeria.util.ESTADO_PREPARACION
import pizzeria.util.TELEFONO_PREDETERMINADO
import pizzeria.util.formatearCorreo
import pizzeria.util.formatearMonto
import pizzeria.util.formatearTelefono
import pizzeria.util.leerEntero
import pizzeria.util.leerTextoObligatorio
import pizzeria.util.normalizarZona

val zonasDisponibles: Set<String> = setOf("Providencia", "Nunoa", "Santiago")

val catalogo: List<Producto> = listOf(
    Producto("Pepperoni", 8990.0, listOf("masa", "salsa", "queso", "pepperoni")),
    Producto("Cuatro Quesos", 9990.0, listOf("masa", "salsa", "queso")),
    Producto("Hawaiana", 9490.0, listOf("masa", "salsa", "queso", "jamon", "pina"))
)

val repartidores: List<Repartidor> = listOf(
    Repartidor("Carlos Muñoz", "911111111", "Providencia"),
    Repartidor("Ana Rojas", "922222222", "Nunoa"),
    Repartidor("Luis Pérez", "933333333", "Santiago")
)

val inventario = Inventario(
    mapOf(
        "masa" to 20,
        "salsa" to 20,
        "queso" to 20,
        "pepperoni" to 10,
        "jamon" to 4,
        "pina" to 4
    )
)

val pedidosDelDia: Array<Pedido?> = arrayOfNulls(CAPACIDAD_PEDIDOS)

fun main() {
    println("==============================================")
    println("  PIZZERÍA - APLICANDO UTILIDADES DE KOTLIN")
    println("==============================================")

    while (true) {
        mostrarMenu()
        when (leerEntero("Seleccione una opción:", 1)) {
            1 -> registrarPedido()
            2 -> cambiarEstadoPedido()
            3 -> reabastecerIngrediente()
            4 -> mostrarReporte()
            5 -> {
                println("Programa finalizado.")
                return
            }
            else -> println("Opción no válida.")
        }
    }
}

fun mostrarMenu() {
    println()
    println("--- Menú ---")
    println("1. Registrar pedido")
    println("2. Cambiar estado de un pedido")
    println("3. Reabastecer ingrediente")
    println("4. Ver reporte del día")
    println("5. Salir")
}

fun registrarPedido() {
    println()
    println("--- Registro de pedido ---")
    val lineas = leerLineas()
    if (lineas.isEmpty()) {
        return
    }
    val indice = pedidosDelDia.indexOfFirst { it == null }
    if (indice == -1) {
        println("No se pueden registrar más pedidos hoy.")
        return
    }

    val faltantes = actualizarInventarioParaLote(inventario, lineas)
    val mensajeStock = when {
        faltantes.isEmpty() -> "Hay ingredientes suficientes. El inventario se actualizó y el pedido fue aceptado."
        else -> mensajeIngredientesFaltantes(faltantes)
    }
    println(mensajeStock)
    if (faltantes.isNotEmpty()) {
        return
    }

    val nombre = leerTextoObligatorio("Ingrese el nombre del cliente:")
    val zona = leerZona()
    println("Ingrese el teléfono de contacto:")
    val telefono = formatearTelefono(readlnOrNull())
    if (telefono == TELEFONO_PREDETERMINADO) {
        println("Teléfono inválido. Se asigna el valor predeterminado: $TELEFONO_PREDETERMINADO")
    }
    println("Ingrese el correo electrónico:")
    val correo = formatearCorreo(readlnOrNull())
    val correoParaNotificar: String? = if (correo == CORREO_PREDETERMINADO) {
        println("Correo inválido. Se asigna el valor predeterminado: $CORREO_PREDETERMINADO")
        null
    } else {
        correo
    }
    println("Ingrese notas del pedido (vacío si no tiene):")
    val notas = readlnOrNull()?.trim()?.takeIf { it.isNotEmpty() }
    val cliente = Cliente(nombre, telefono, correo, zona, notas)
    val repartidor = repartidores.find { normalizarZona(it.zona) == normalizarZona(zona) } ?: repartidores.first()

    val pedido = Pedido(indice + 1, cliente, lineas, repartidor)
    pedidosDelDia[indice] = pedido
    mostrarResumen(pedido)
    correoParaNotificar?.let { destino ->
        println("Notificación enviada al cliente registrado: $destino")
    }
}

fun leerLineas(): List<LineaPedido> {
    println("--- Catálogo ---")
    for (indice in catalogo.indices) {
        val numero = indice + 1
        println("$numero. ${catalogo[indice].detallarProducto()}")
    }

    val lineas = mutableListOf<LineaPedido>()
    var terminado = false
    while (!terminado) {
        val opcion = leerEntero("Ingrese el número del producto (0 para terminar):", 0)
        when {
            opcion == 0 && lineas.isEmpty() -> println("Agregue al menos un producto.")
            opcion == 0 -> terminado = true
            opcion in 1..catalogo.size -> {
                val cantidad = leerEntero(
                    "Ingrese la cantidad de pizzas. El costo del pedido se calcula con este dato:",
                    1
                )
                lineas.add(LineaPedido(catalogo[opcion - 1], cantidad))
            }
            else -> println("Ese producto no existe.")
        }
    }
    return lineas
}

fun leerZona(): String {
    val zonas = zonasDisponibles.joinToString(", ")
    println("Ingrese la zona de entrega ($zonas):")
    val entrada = readlnOrNull()?.trim()
    return if (entrada.isNullOrBlank()) zonasDisponibles.first() else entrada
}

fun cambiarEstadoPedido() {
    if (pedidosDelDia.all { it == null }) {
        println("No hay pedidos registrados.")
        return
    }
    println()
    println("--- Pedidos del día ---")
    for (pedido in pedidosDelDia) {
        if (pedido != null) {
            println("ID ${pedido.id}: ${pedido.cliente.nombre} - ${pedido.estado}")
        }
    }
    val id = leerEntero("Ingrese el id del pedido:", 1)
    val pedido = pedidosDelDia.find { it?.id == id }
    if (pedido == null) {
        println("No existe un pedido con ese id.")
        return
    }
    println("Ingrese el nuevo estado ($ESTADO_LISTO o $ESTADO_EN_CAMINO):")
    val nuevoEstado = readlnOrNull()?.trim()
    val mensaje = if (nuevoEstado == ESTADO_EN_CAMINO) {
        pedido.repartidor.entregarPedido(pedido)
    } else {
        pedido.cambiarEstado(nuevoEstado ?: "")
    }
    println(mensaje)
}

fun reabastecerIngrediente() {
    println()
    println("Stock actual: ${inventario.descripcion()}")
    println("Ingrese el nombre del ingrediente:")
    val nombre = readlnOrNull()
    if (nombre.isNullOrBlank()) {
        println("Debe indicar un ingrediente.")
        return
    }
    val cantidad = leerEntero("Ingrese la cantidad a reponer:", 1)
    println(inventario.reabastecer(nombre, cantidad))
}

fun mostrarReporte() {
    val registrados = pedidosDelDia.filterNotNull()
    val pendientes = registrados.filter {
        it.estado == ESTADO_PREPARACION || it.estado == ESTADO_LISTO
    }
    val completados = registrados.filter { it.estado == ESTADO_EN_CAMINO }

    println()
    println("==============================================")
    println("             REPORTE DEL DÍA")
    println("==============================================")
    if (registrados.isEmpty()) {
        println("No hay pedidos registrados.")
        return
    }

    println("Pendientes: ${pendientes.size}")
    println("Completados: ${completados.size}")
    println()
    for (pedido in pedidosDelDia) {
        if (pedido != null) {
            val pizzas = pedido.lineas.joinToString(", ") { "${it.cantidad} x ${it.producto.nombre}" }
            val total = pedido.calcularTotal().totalPedido
            println("Cliente: ${pedido.cliente.nombre}")
            println("Pizzas: $pizzas")
            println("Total: ${formatearMonto(total)}")
            println("Estado: ${pedido.estado}")
            println()
        }
    }
    println("Stock actual: ${inventario.descripcion()}")
}

fun mostrarResumen(pedido: Pedido) {
    val cliente = pedido.cliente
    val totales = pedido.calcularTotal()
    val textoDescuento = if (totales.descuento > 0.0) {
        "Se aplicó un 10% de descuento por superar las 3 pizzas."
    } else {
        "No se aplicó descuento. El pedido no supera las 3 pizzas."
    }

    println()
    println("==============================================")
    println("            RESUMEN DEL PEDIDO")
    println("==============================================")
    println("DATOS DEL CLIENTE")
    println("Nombre:    ${cliente.nombre}")
    println("Teléfono:  ${cliente.contacto}")
    println("Correo:    ${cliente.correo}")
    println("Zona:      ${cliente.zona}")
    println("Notas:     ${cliente.notasVisibles()}")
    println("Ficha:     ${cliente.descripcion()}")
    println()
    println("PRODUCTOS DEL PEDIDO")
    for (linea in pedido.lineas) {
        println("Producto:  ${linea.producto.nombre}")
        println("Precio:    ${formatearMonto(linea.producto.precio)}")
        println("Cantidad:  ${linea.cantidad}")
        println("Detalle:   ${linea.producto.detallarProducto()}")
    }
    println("Ingredientes distintos: ${pedido.ingredientesDistintos.joinToString(", ")}")
    println()
    println("TOTALES DEL PEDIDO")
    println("Subtotal:   ${formatearMonto(totales.subtotal)}")
    println("Descuento:  ${formatearMonto(totales.descuento)}")
    println("Impuestos:  ${formatearMonto(totales.impuestos)}")
    println("Total final: ${formatearMonto(totales.totalPedido)}")
    println("Comprobación: ${formatearMonto(totales.subtotal - totales.descuento + totales.impuestos)}")
    println(textoDescuento)
    println()
    println("ESTADO DEL PEDIDO")
    println("ID:        ${pedido.id}")
    println("Estado:    ${pedido.estado}")
    println("Repartidor: ${pedido.repartidor.descripcion()}")
    println("Stock restante: ${inventario.descripcion()}")
    println("==============================================")
}
