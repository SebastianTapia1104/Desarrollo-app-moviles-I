package com.duoc.pizzeriaapp.inventario

class Inventario(cantidadesIniciales: Map<String, Int>) {
    private val cantidades: MutableMap<String, Int> = cantidadesIniciales.toMutableMap()

    fun disponible(ingrediente: String): Int = cantidades[ingrediente] ?: 0

    fun ingredientes(): Set<String> = cantidades.keys.toSet()

    fun descripcion(): String {
        return cantidades.entries.joinToString(", ") { "${it.key}: ${it.value}" }
    }

    internal fun descontar(necesarios: Map<String, Int>) {
        for ((ingrediente, cantidad) in necesarios) {
            val actual = cantidades[ingrediente] ?: 0
            cantidades[ingrediente] = actual - cantidad
        }
    }

    fun reabastecer(ingrediente: String, cantidad: Int): String {
        if (cantidad <= 0) {
            return "La cantidad debe ser mayor que cero."
        }
        val clave = cantidades.keys.find { it.equals(ingrediente.trim(), ignoreCase = true) }
        return if (clave == null) {
            "El ingrediente no está en el inventario. Ingredientes: ${descripcion()}."
        } else {
            cantidades[clave] = (cantidades[clave] ?: 0) + cantidad
            "Se reabasteció $clave. Stock actual: ${cantidades[clave]}."
        }
    }
}
