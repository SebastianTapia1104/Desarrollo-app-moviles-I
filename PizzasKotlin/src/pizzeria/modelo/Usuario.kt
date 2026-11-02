package pizzeria.modelo

import pizzeria.util.ESTADO_EN_CAMINO
import pizzeria.util.ESTADO_LISTO
import pizzeria.util.NOTAS_PREDETERMINADAS

open class Usuario(
    val nombre: String,
    val contacto: String
) {
    protected fun formatearContacto(): String = "Contacto: $contacto"

    open fun descripcion(): String = "$nombre - ${formatearContacto()}"
}

class Cliente(
    nombre: String,
    contacto: String,
    val correo: String,
    val zona: String,
    val notas: String?
) : Usuario(nombre, contacto) {
    fun notasVisibles(): String {
        return notas?.trim()?.takeIf { it.isNotEmpty() } ?: NOTAS_PREDETERMINADAS
    }

    override fun descripcion(): String {
        return "Cliente: $nombre. ${formatearContacto()}. Correo: $correo. Zona: $zona."
    }
}

class Repartidor(
    nombre: String,
    contacto: String,
    val zona: String
) : Usuario(nombre, contacto) {
    fun entregarPedido(pedido: Pedido): String {
        return if (pedido.estado == ESTADO_LISTO) {
            pedido.cambiarEstado(ESTADO_EN_CAMINO)
        } else {
            "El repartidor solo retira pedidos en estado $ESTADO_LISTO. Estado actual: ${pedido.estado}."
        }
    }

    override fun descripcion(): String {
        return "Repartidor: $nombre. ${formatearContacto()}. Zona: $zona."
    }
}
