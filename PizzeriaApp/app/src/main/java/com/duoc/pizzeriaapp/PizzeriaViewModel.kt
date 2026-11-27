package com.duoc.pizzeriaapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.pizzeriaapp.datos.RegistroPizzeria
import com.duoc.pizzeriaapp.datos.ResumenSistema
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Seccion(val titulo: String) {
    INICIO("Inicio"),
    CLIENTES("Clientes"),
    PRODUCTOS("Productos"),
    PEDIDOS("Pedidos")
}

class PizzeriaViewModel : ViewModel() {
    private val registro = RegistroPizzeria()

    private val _resumen = MutableLiveData<ResumenSistema>()
    val resumen: LiveData<ResumenSistema> = _resumen

    private val _aviso = MutableLiveData("")
    val aviso: LiveData<String> = _aviso

    private val _cargando = MutableLiveData(true)
    val cargando: LiveData<Boolean> = _cargando

    private val _mensajeCarga = MutableLiveData("Cargando datos...")
    val mensajeCarga: LiveData<String> = _mensajeCarga

    val catalogo = registro.catalogo
    val zonas = RegistroPizzeria.zonas

    init {
        viewModelScope.launch {
            cargarResumenInicial()
        }
    }

    fun registrarPedido(
        nombre: String,
        correo: String,
        telefono: String,
        zona: String,
        indiceProducto: Int,
        cantidadTexto: String
    ) {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeCarga.value = "Registrando pedido..."
            val resultado = withContext(Dispatchers.Default) {
                registro.registrar(nombre, correo, telefono, zona, indiceProducto, cantidadTexto)
            }
            _aviso.value = resultado.mensaje
            _mensajeCarga.value = "Generando resumen..."
            delay(450)
            publicar()
            _cargando.value = false
        }
    }

    suspend fun prepararSeccion(seccion: Seccion) {
        _cargando.value = true
        _mensajeCarga.value = when (seccion) {
            Seccion.INICIO -> "Generando resumen..."
            Seccion.CLIENTES -> "Cargando clientes..."
            Seccion.PRODUCTOS -> "Cargando productos..."
            Seccion.PEDIDOS -> "Cargando pedidos..."
        }
        delay(550)
        withContext(Dispatchers.Default) {
            registro.resumen()
        }
        publicar()
        _cargando.value = false
    }

    private suspend fun cargarResumenInicial() {
        _cargando.value = true
        _mensajeCarga.value = "Cargando datos..."
        delay(1600)
        _mensajeCarga.value = "Generando resumen..."
        withContext(Dispatchers.Default) {
            registro.cargarDemostracion()
        }
        delay(900)
        publicar()
        _cargando.value = false
    }

    private fun publicar() {
        _resumen.value = registro.resumen()
    }
}
