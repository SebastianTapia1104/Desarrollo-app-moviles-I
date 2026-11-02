package pizzeria.modelo

class Producto(
    val nombre: String,
    val precio: Double,
    private val ingredientes: List<String>
) {
    fun detallarProducto(): String {
        val lista = ingredientes.joinToString(", ")
        return "$nombre - Precio: $precio - Ingredientes: $lista"
    }

    fun ingredientesRequeridos(): List<String> = ingredientes
}

class LineaPedido(
    val producto: Producto,
    val cantidad: Int
)
