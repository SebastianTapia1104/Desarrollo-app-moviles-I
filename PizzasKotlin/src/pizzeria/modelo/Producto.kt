package pizzeria.modelo

import kotlin.reflect.full.findAnnotation
import pizzeria.util.formatearMonto

enum class CategoriaProducto(val texto: String) {
    PIZZA("pizza"),
    BEBIDA("bebida"),
    INGREDIENTE("ingrediente")
}

open class Producto(
    val nombre: String,
    val precio: Double,
    val categoria: CategoriaProducto,
    private val ingredientes: List<String>
) {
    fun detallarProducto(): String {
        val lista = ingredientes.joinToString(", ")
        return "$nombre - Precio: ${formatearMonto(precio)} - Categoría: ${categoria.texto} - Ingredientes: $lista"
    }

    fun ingredientesRequeridos(): List<String> = ingredientes

    fun esPromocionable(): Boolean = this::class.findAnnotation<Promocionable>() != null

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is Producto) {
            return false
        }
        return nombre.equals(other.nombre, ignoreCase = true) && categoria == other.categoria
    }

    override fun hashCode(): Int {
        return nombre.lowercase().hashCode() * 31 + categoria.hashCode()
    }
}

@Promocionable
class PizzaPepperoni : Producto(
    "Pepperoni",
    8990.0,
    CategoriaProducto.PIZZA,
    listOf("masa", "salsa", "queso", "pepperoni")
)

class PizzaCuatroQuesos : Producto(
    "Cuatro Quesos",
    9990.0,
    CategoriaProducto.PIZZA,
    listOf("masa", "salsa", "queso")
)

@Promocionable
class PizzaHawaiana : Producto(
    "Hawaiana",
    9490.0,
    CategoriaProducto.PIZZA,
    listOf("masa", "salsa", "queso", "jamon", "pina")
)
