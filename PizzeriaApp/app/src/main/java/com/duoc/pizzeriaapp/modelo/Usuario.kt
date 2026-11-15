package com.duoc.pizzeriaapp.modelo

import com.duoc.pizzeriaapp.util.NOTAS_PREDETERMINADAS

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
    operator fun component1(): String = nombre

    operator fun component2(): String = correo

    operator fun component3(): String = contacto

    fun notasVisibles(): String {
        return notas?.trim()?.takeIf { it.isNotEmpty() } ?: NOTAS_PREDETERMINADAS
    }

    override fun descripcion(): String {
        return "Cliente: $nombre. ${formatearContacto()}. Correo: $correo. Zona: $zona."
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is Cliente) {
            return false
        }
        return nombre.equals(other.nombre, ignoreCase = true) &&
            correo.equals(other.correo, ignoreCase = true)
    }

    override fun hashCode(): Int {
        return nombre.lowercase().hashCode() * 31 + correo.lowercase().hashCode()
    }
}

class Repartidor(
    nombre: String,
    contacto: String,
    val zona: String,
    var disponible: Boolean = true
) : Usuario(nombre, contacto) {
    fun carga(pedidos: List<Pedido>): Int {
        return pedidos.count { it.repartidor === this && it.estado != EstadoPedido.EN_CAMINO }
    }

    fun entregarPedido(pedido: Pedido): String {
        return if (pedido.estado == EstadoPedido.LISTO) {
            pedido.cambiarEstado(EstadoPedido.EN_CAMINO)
        } else {
            "El repartidor solo retira pedidos en estado ${EstadoPedido.LISTO.texto}. Estado actual: ${pedido.estado.texto}."
        }
    }

    override fun descripcion(): String {
        return "Repartidor: $nombre. ${formatearContacto()}. Zona: $zona. Disponible: $disponible."
    }
}
