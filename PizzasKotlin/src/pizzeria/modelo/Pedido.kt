package pizzeria.modelo

import pizzeria.servicio.calcularTotalesPedido
import pizzeria.util.ESTADO_EN_CAMINO
import pizzeria.util.ESTADO_LISTO
import pizzeria.util.ESTADO_PREPARACION

class TotalesPedido(
    val subtotal: Double,
    val descuento: Double,
    val impuestos: Double,
    val totalPedido: Double
)

class Pedido(
    val id: Int,
    val cliente: Cliente,
    val lineas: List<LineaPedido>,
    val repartidor: Repartidor
) {
    var estado: String = ESTADO_PREPARACION
        private set

    val productos: List<Producto> = lineas.map { it.producto }
    val ingredientesDistintos: Set<String> = productos
        .flatMap { it.ingredientesRequeridos() }
        .toSet()
    val totales: TotalesPedido = calcularTotalesPedido(lineas)

    fun calcularTotal(): TotalesPedido = totales

    fun cambiarEstado(nuevoEstado: String): String {
        return when (estado) {
            ESTADO_PREPARACION -> {
                if (nuevoEstado == ESTADO_LISTO) {
                    estado = nuevoEstado
                    "El pedido $id cambió a $estado."
                } else {
                    "Transición no permitida. Desde $estado solo puede pasar a $ESTADO_LISTO."
                }
            }
            ESTADO_LISTO -> {
                if (nuevoEstado == ESTADO_EN_CAMINO) {
                    estado = nuevoEstado
                    "El pedido $id cambió a $estado."
                } else {
                    "Transición no permitida. Desde $estado solo puede pasar a $ESTADO_EN_CAMINO."
                }
            }
            else -> "El pedido ya está $estado y no admite otro cambio."
        }
    }
}
