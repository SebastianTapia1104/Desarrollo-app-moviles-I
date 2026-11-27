package com.duoc.pizzeriaapp.servicio

import kotlin.reflect.KClass
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.full.memberProperties

fun describirClase(clase: KClass<*>): String {
    val propiedades = clase.memberProperties.joinToString(", ") { it.name }
    val metodos = clase.memberFunctions.joinToString(", ") { it.name }
    return "${clase.simpleName}: propiedades [$propiedades]; métodos [$metodos]"
}
