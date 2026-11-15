package com.duoc.pizzeriaapp.util

import java.time.LocalDate

/**
 * Fracción aplicada sobre el subtotal. El resultado se redondea al centavo con HALF_UP.
 */
const val PORCENTAJE_DESCUENTO = 0.10
const val CANTIDAD_MINIMA_DESCUENTO = 3

/**
 * Unidades de cada ingrediente de la receta que consume una pizza.
 * La cantidad necesaria se obtiene multiplicando esta constante por la cantidad de pizzas.
 */
const val INGREDIENTES_POR_PIZZA = 1

const val PORCENTAJE_IVA = 0.19
const val PORCENTAJE_PROMOCION = 0.05
const val NOTAS_PREDETERMINADAS = "Sin notas"
const val CAPACIDAD_PEDIDOS = 20
const val CANTIDAD_MINIMA_PRODUCTOS = 1
const val CANTIDAD_MAXIMA_PRODUCTOS = 100
const val CARGA_MAXIMA_REPARTIDOR = 3

val INICIO_PROMOCION: LocalDate = LocalDate.of(2026, 11, 1)
val FIN_PROMOCION: LocalDate = LocalDate.of(2026, 11, 30)
