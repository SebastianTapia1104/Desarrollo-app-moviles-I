package com.duoc.pizzeriaapp.modelo

enum class EstadoPedido(val texto: String) {
    EN_PREPARACION("En preparación"),
    LISTO("Listo"),
    EN_CAMINO("En camino");

    companion object {
        fun desdeTexto(texto: String?): EstadoPedido? {
            val limpio = texto?.trim() ?: return null
            return entries.find { it.texto.equals(limpio, ignoreCase = true) }
        }
    }
}
