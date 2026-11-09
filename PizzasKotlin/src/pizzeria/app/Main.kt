package pizzeria.app

import pizzeria.inventario.Inventario
import pizzeria.modelo.Cliente
import pizzeria.modelo.EstadoPedido
import pizzeria.modelo.LineaPedido
import pizzeria.modelo.Pedido
import pizzeria.modelo.PizzaCuatroQuesos
import pizzeria.modelo.PizzaHawaiana
import pizzeria.modelo.PizzaPepperoni
import pizzeria.modelo.Producto
import pizzeria.modelo.Repartidor
import pizzeria.servicio.actualizarInventarioParaLote
import pizzeria.servicio.describirClase
import pizzeria.servicio.mensajeIngredientesFaltantes
import pizzeria.util.CANTIDAD_MAXIMA_PRODUCTOS
import pizzeria.util.CANTIDAD_MINIMA_DESCUENTO
import pizzeria.util.CANTIDAD_MINIMA_PRODUCTOS
import pizzeria.util.CAPACIDAD_PEDIDOS
import pizzeria.util.CARGA_MAXIMA_REPARTIDOR
import pizzeria.util.FIN_PROMOCION
import pizzeria.util.INICIO_PROMOCION
import pizzeria.util.PORCENTAJE_DESCUENTO
import pizzeria.util.PORCENTAJE_PROMOCION
import pizzeria.util.formatearMonto
import pizzeria.util.leerCorreo
import pizzeria.util.leerEntero
import pizzeria.util.leerFecha
import pizzeria.util.leerTelefono
import pizzeria.util.leerTextoObligatorio
import pizzeria.util.normalizarZona

val zonasDisponibles: Set<String> = setOf("Providencia", "Nunoa", "Santiago")

val catalogo: List<Producto> = listOf(
    PizzaPepperoni(),
    PizzaCuatroQuesos(),
    PizzaHawaiana()
)

val repartidores: List<Repartidor> = listOf(
    Repartidor("Carlos Muñoz", "911111111", "Providencia"),
    Repartidor("Diego Soto", "944444444", "Providencia"),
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
val clientesRegistrados: MutableSet<Cliente> = mutableSetOf()
val productosRegistrados: MutableSet<Producto> = mutableSetOf()

fun main() {
    println("==============================================")
    println("  PIZZERÍA - CREANDO SOLUCIONES CON KOTLIN")
    println("==============================================")

    while (true) {
        mostrarMenu()
        when (leerEntero("Seleccione una opción:", 1)) {
            1 -> registrarPedido()
            2 -> cambiarEstadoPedido()
            3 -> reabastecerIngrediente()
            4 -> mostrarReporte()
            5 -> combinarPedidos()
            6 -> {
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
    println("5. Combinar dos pedidos")
    println("6. Salir")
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

    val nombre = leerTextoObligatorio("Ingrese el nombre del cliente:")
    val zona = leerZona()
    val telefono = leerTelefono()
    val correo = leerCorreo()
    val fecha = leerFecha()
    println("Ingrese notas del pedido (vacío si no tiene):")
    val notas = readlnOrNull()?.trim()?.takeIf { it.isNotEmpty() }
    val cliente = registrarCliente(Cliente(nombre, telefono, correo, zona, notas))

    val repartidor = seleccionarRepartidor(cliente.zona)
    if (repartidor == null) {
        println("No hay repartidores disponibles en ${cliente.zona}. El pedido no se registró y el inventario no cambió.")
        println("Stock sin cambios: ${inventario.descripcion()}")
        return
    }

    val faltantes = actualizarInventarioParaLote(inventario, lineas)
    val mensajeStock = when {
        faltantes.isEmpty() -> "Hay ingredientes suficientes. El inventario se actualizó y el pedido fue aceptado."
        else -> mensajeIngredientesFaltantes(faltantes)
    }
    println(mensajeStock)
    if (faltantes.isNotEmpty()) {
        println("Stock sin cambios: ${inventario.descripcion()}")
        return
    }

    val pedido = Pedido(indice + 1, cliente, lineas.toMutableList(), repartidor, fecha)
    pedidosDelDia[indice] = pedido
    registrarProductos(lineas)
    mostrarResumen(pedido)
    cliente.correo.let { destino ->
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
                    "Ingrese la cantidad de pizzas ($CANTIDAD_MINIMA_PRODUCTOS a $CANTIDAD_MAXIMA_PRODUCTOS):",
                    CANTIDAD_MINIMA_PRODUCTOS,
                    CANTIDAD_MAXIMA_PRODUCTOS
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
    while (true) {
        println("Ingrese la zona de entrega ($zonas):")
        val entrada = readlnOrNull()?.trim() ?: ""
        val encontrada = zonasDisponibles.find { normalizarZona(it) == normalizarZona(entrada) }
        if (encontrada != null) {
            return encontrada
        }
        println("Zona no disponible. Elija una de estas opciones: $zonas.")
    }
}

fun seleccionarRepartidor(zona: String): Repartidor? {
    val activos = pedidosDelDia.filterNotNull()
    return repartidores
        .filter { normalizarZona(it.zona) == normalizarZona(zona) && it.disponible }
        .filter { it.carga(activos) < CARGA_MAXIMA_REPARTIDOR }
        .minByOrNull { it.carga(activos) }
}

fun registrarCliente(cliente: Cliente): Cliente {
    val existente = clientesRegistrados.find { it == cliente }
    if (existente != null) {
        println("El cliente ya estaba registrado con el mismo nombre y correo. No se duplica.")
        return existente
    }
    clientesRegistrados.add(cliente)
    return cliente
}

fun registrarProductos(lineas: List<LineaPedido>) {
    for (linea in lineas) {
        val agregado = productosRegistrados.add(linea.producto)
        if (!agregado) {
            val categoria = linea.producto.categoria.texto
            println("El producto ${linea.producto.nombre} ($categoria) ya estaba registrado y no se duplica.")
        }
    }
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
            println("ID ${pedido.id}: ${pedido.cliente.nombre} - ${pedido.estado.texto}")
        }
    }
    val id = leerEntero("Ingrese el id del pedido:", 1)
    val pedido = pedidosDelDia.find { it?.id == id }
    if (pedido == null) {
        println("No existe un pedido con ese id.")
        return
    }
    println("Ingrese el nuevo estado (${EstadoPedido.LISTO.texto} o ${EstadoPedido.EN_CAMINO.texto}):")
    val nuevoEstado = EstadoPedido.desdeTexto(readlnOrNull())
    if (nuevoEstado == null) {
        println("Ese estado no existe.")
        return
    }
    val mensaje = if (nuevoEstado == EstadoPedido.EN_CAMINO) {
        pedido.repartidor.entregarPedido(pedido)
    } else {
        pedido.cambiarEstado(nuevoEstado)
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
    val cantidad = leerEntero(
        "Ingrese la cantidad a reponer ($CANTIDAD_MINIMA_PRODUCTOS a $CANTIDAD_MAXIMA_PRODUCTOS):",
        CANTIDAD_MINIMA_PRODUCTOS,
        CANTIDAD_MAXIMA_PRODUCTOS
    )
    println(inventario.reabastecer(nombre, cantidad))
}

fun mostrarReporte() {
    val registrados = pedidosDelDia.filterNotNull()
    val pendientes = registrados.filter {
        it.estado == EstadoPedido.EN_PREPARACION || it.estado == EstadoPedido.LISTO
    }
    val completados = registrados.filter { it.estado == EstadoPedido.EN_CAMINO }

    println()
    println("==============================================")
    println("             REPORTE DEL DÍA")
    println("==============================================")
    if (registrados.isEmpty()) {
        println("No hay pedidos registrados.")
        println("Stock actual: ${inventario.descripcion()}")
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
            println("Estado: ${pedido.estado.texto}")
            println()
        }
    }
    println("Stock actual: ${inventario.descripcion()}")
}

fun combinarPedidos() {
    val registrados = pedidosDelDia.filterNotNull()
    if (registrados.size < 2) {
        println("Se necesitan al menos dos pedidos para combinarlos.")
        return
    }
    println()
    println("--- Pedidos disponibles ---")
    for (pedido in registrados) {
        println("ID ${pedido.id}: ${pedido.cliente.nombre} - ${pedido.estado.texto}")
    }
    val idPrimero = leerEntero("Ingrese el id del primer pedido:", 1)
    val idSegundo = leerEntero("Ingrese el id del segundo pedido:", 1)
    val primero = pedidosDelDia.find { it?.id == idPrimero }
    val segundo = pedidosDelDia.find { it?.id == idSegundo }
    if (primero == null || segundo == null || primero.id == segundo.id) {
        println("Elija dos pedidos distintos que existan.")
        return
    }
    val indice = pedidosDelDia.indexOfFirst { it == null }
    if (indice == -1) {
        println("No se pueden registrar más pedidos hoy.")
        return
    }
    val combinado = (primero + segundo).copiarConId(indice + 1)
    pedidosDelDia[indice] = combinado
    println("Pedidos $idPrimero y $idSegundo combinados con el operador +. El inventario no se descuenta de nuevo.")
    mostrarResumen(combinado)
}

fun mostrarResumen(pedido: Pedido) {
    println()
    println("==============================================")
    println("            RESUMEN DEL PEDIDO")
    println("==============================================")
    mostrarSeccionCliente(pedido)
    mostrarSeccionProductos(pedido)
    mostrarSeccionTotales(pedido)
    mostrarSeccionEstado(pedido)
    mostrarSeccionAvanzada(pedido)
    println("==============================================")
}

fun mostrarSeccionCliente(pedido: Pedido) {
    val (nombre, correo, telefono) = pedido.cliente
    println("DATOS DEL CLIENTE")
    println("Nombre:    $nombre")
    println("Teléfono:  $telefono")
    println("Correo:    $correo")
    println("Zona:      ${pedido.cliente.zona}")
    println("Fecha:     ${pedido.fecha}")
    println("Notas:     ${pedido.cliente.notasVisibles()}")
    println("Ficha:     ${pedido.cliente.descripcion()}")
    println()
}

fun mostrarSeccionProductos(pedido: Pedido) {
    println("PRODUCTOS DEL PEDIDO")
    for (linea in pedido.lineas) {
        val marca = if (linea.producto.esPromocionable()) "sí" else "no"
        println("Producto:      ${linea.producto.nombre}")
        println("Precio:        ${formatearMonto(linea.producto.precio)}")
        println("Cantidad:      ${linea.cantidad}")
        println("Promocionable: $marca")
        println("Detalle:       ${linea.producto.detallarProducto()}")
    }
    println("Ingredientes distintos: ${pedido.ingredientesDistintos.joinToString(", ")}")
    println()
}

fun mostrarSeccionTotales(pedido: Pedido) {
    val totales = pedido.calcularTotal()
    val porcentajeCantidad = (PORCENTAJE_DESCUENTO * 100).toInt()
    val porcentajePromocion = (PORCENTAJE_PROMOCION * 100).toInt()
    val textoCantidad = if (totales.descuentoCantidad > 0.0) {
        "Se aplicó un $porcentajeCantidad% de descuento por superar las $CANTIDAD_MINIMA_DESCUENTO pizzas."
    } else {
        "No se aplicó descuento por cantidad. El pedido no supera las $CANTIDAD_MINIMA_DESCUENTO pizzas."
    }
    val enPromocion = pedido.fecha in INICIO_PROMOCION..FIN_PROMOCION
    val textoPromocion = if (totales.descuentoPromocion > 0.0) {
        "Se aplicó un $porcentajePromocion% adicional a los productos promocionables. La fecha está entre $INICIO_PROMOCION y $FIN_PROMOCION."
    } else if (enPromocion) {
        "La fecha está en la promoción, pero este pedido no incluye productos promocionables."
    } else {
        "La fecha está fuera de la promoción ($INICIO_PROMOCION a $FIN_PROMOCION)."
    }
    val comprobacion = totales.subtotal - totales.descuentoCantidad - totales.descuentoPromocion + totales.impuestos

    println("TOTALES DEL PEDIDO")
    println("Subtotal:              ${formatearMonto(totales.subtotal)}")
    println("Descuento por cantidad: ${formatearMonto(totales.descuentoCantidad)}")
    println("Descuento promoción:   ${formatearMonto(totales.descuentoPromocion)}")
    println("Impuestos:             ${formatearMonto(totales.impuestos)}")
    println("Total final:           ${formatearMonto(totales.totalPedido)}")
    println("Comprobación:          ${formatearMonto(comprobacion)}")
    println(textoCantidad)
    println(textoPromocion)
    println()
}

fun mostrarSeccionEstado(pedido: Pedido) {
    println("ESTADO DEL PEDIDO")
    println("ID:         ${pedido.id}")
    println("Estado:     ${pedido.estado.texto}")
    println("Repartidor: ${pedido.repartidor.descripcion()}")
    println("Carga del repartidor: ${pedido.repartidor.carga(pedidosDelDia.filterNotNull())}")
    println("Stock restante: ${inventario.descripcion()}")
    println()
}

fun mostrarSeccionAvanzada(pedido: Pedido) {
    val (cliente, productos, total) = pedido
    val (nombre, correo, telefono) = cliente
    val promocionables = productos.filter { it.esPromocionable() }.map { it.nombre }.toSet()
    val otraPepperoni = PizzaPepperoni()
    val pepperoniCatalogo = catalogo.filterIsInstance<PizzaPepperoni>().first()
    val cuatroQuesos = catalogo.filterIsInstance<PizzaCuatroQuesos>().first()

    println("FUNCIONES AVANZADAS")
    println("Cliente desestructurado: $nombre, $correo, $telefono")
    println("Pedido desestructurado: ${productos.size} producto(s), total ${formatearMonto(total)}")
    val textoPromocionables = if (promocionables.isEmpty()) {
        "ninguno"
    } else {
        promocionables.joinToString(", ")
    }
    println("Productos promocionables: $textoPromocionables")
    println("Igualdad de productos: Pepperoni == otra Pepperoni es ${pepperoniCatalogo == otraPepperoni}")
    println("Igualdad de productos: Pepperoni == Cuatro Quesos es ${pepperoniCatalogo == cuatroQuesos}")
    println("Clientes distintos por nombre y correo: ${clientesRegistrados.size}")
    println("Productos distintos por nombre y categoría: ${productosRegistrados.size}")
    println(describirClase(Pedido::class))
    println(describirClase(Producto::class))
    println(describirClase(Cliente::class))
}
