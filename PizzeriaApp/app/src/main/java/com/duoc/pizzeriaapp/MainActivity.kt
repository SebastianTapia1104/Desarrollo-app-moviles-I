package com.duoc.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalPizza
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.pizzeriaapp.datos.ResumenSistema
import com.duoc.pizzeriaapp.ui.theme.PizzeriaAppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PizzeriaAppTheme {
                val modelo: PizzeriaViewModel = viewModel()
                PantallaInicio(modelo)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(modelo: PizzeriaViewModel) {
    val resumen by modelo.resumen.observeAsState()
    val aviso by modelo.aviso.observeAsState("")
    val cargando by modelo.cargando.observeAsState(true)
    val mensajeCarga by modelo.mensajeCarga.observeAsState("Cargando datos...")
    var seccion by remember { mutableStateOf(Seccion.INICIO) }
    var visible by rememberSaveable { mutableStateOf(false) }
    var menuAbierto by rememberSaveable { mutableStateOf(false) }
    val alcance = rememberCoroutineScope()

    LaunchedEffect(cargando) {
        if (!cargando) {
            visible = true
        }
    }

    fun irA(destino: Seccion) {
        menuAbierto = false
        if (destino == seccion || cargando) {
            return
        }
        alcance.launch {
            visible = false
            delay(320)
            seccion = destino
            modelo.prepararSeccion(destino)
            visible = true
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(seccion.titulo) },
                navigationIcon = {
                    Box {
                        IconButton(onClick = { menuAbierto = true }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Abrir menú")
                        }
                        DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                            OpcionMenu(Seccion.INICIO, Icons.Filled.Home) { irA(it) }
                            OpcionMenu(Seccion.CLIENTES, Icons.Filled.Person) { irA(it) }
                            OpcionMenu(Seccion.PRODUCTOS, Icons.Filled.LocalPizza) { irA(it) }
                            OpcionMenu(Seccion.PEDIDOS, Icons.Filled.Receipt) { irA(it) }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (cargando) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator()
                    Text(mensajeCarga)
                }
            }
            AnimatedVisibility(
                visible = visible && !cargando,
                enter = fadeIn(tween(durationMillis = 500)),
                exit = fadeOut(tween(durationMillis = 300))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (seccion) {
                        Seccion.INICIO -> ContenidoInicio(resumen)
                        Seccion.CLIENTES -> ListaSimple("Clientes registrados", resumen?.clientes.orEmpty())
                        Seccion.PRODUCTOS -> ListaSimple("Catálogo", resumen?.productos.orEmpty())
                        Seccion.PEDIDOS -> ContenidoPedidos(modelo, resumen, aviso)
                    }
                }
            }
        }
    }
}

@Composable
fun OpcionMenu(seccion: Seccion, icono: ImageVector, alElegir: (Seccion) -> Unit) {
    DropdownMenuItem(
        text = { Text(seccion.titulo) },
        leadingIcon = { Icon(icono, contentDescription = seccion.titulo) },
        onClick = { alElegir(seccion) }
    )
}

@Composable
fun ContenidoInicio(resumen: ResumenSistema?) {
    Text(
        text = stringResource(R.string.bienvenida),
        style = MaterialTheme.typography.headlineSmall
    )
    TarjetaResumen(resumen)
    Text(
        text = "Stock: ${resumen?.stock ?: ""}",
        style = MaterialTheme.typography.bodySmall
    )
}

@Composable
fun TarjetaResumen(resumen: ResumenSistema?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Resumen", style = MaterialTheme.typography.titleMedium)
            if (resumen == null) {
                Text("Generando resumen...")
            } else {
                Text("Clientes registrados: ${resumen.totalClientes}")
                Text("Pedidos realizados: ${resumen.totalPedidos}")
                Text("Último cliente: ${resumen.ultimoCliente}")
            }
        }
    }
}

@Composable
fun ListaSimple(titulo: String, lineas: List<String>) {
    Text(titulo, style = MaterialTheme.typography.titleMedium)
    if (lineas.isEmpty()) {
        Text("Todavía no hay datos en esta sección.")
    } else {
        lineas.forEach { linea -> Text(linea) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContenidoPedidos(modelo: PizzeriaViewModel, resumen: ResumenSistema?, aviso: String) {
    FormularioPedido(modelo)
    if (aviso.isNotBlank()) {
        Text(text = aviso, style = MaterialTheme.typography.bodyMedium)
    }
    ListaSimple("Pedidos realizados", resumen?.pedidos.orEmpty())
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormularioPedido(modelo: PizzeriaViewModel) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var zona by rememberSaveable { mutableStateOf(modelo.zonas.first()) }
    var producto by rememberSaveable { mutableIntStateOf(0) }
    var cantidad by rememberSaveable { mutableStateOf("1") }

    Text("Nuevo pedido", style = MaterialTheme.typography.titleMedium)
    OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(correo, { correo = it }, label = { Text("Correo") }, modifier = Modifier.fillMaxWidth())
    OutlinedTextField(telefono, { telefono = it }, label = { Text("Teléfono (12 dígitos)") }, modifier = Modifier.fillMaxWidth())
    Text("Zona")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        modelo.zonas.forEach { opcion ->
            FilterChip(selected = zona == opcion, onClick = { zona = opcion }, label = { Text(opcion) })
        }
    }
    Text("Pizza")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        modelo.catalogo.forEachIndexed { indice, pizza ->
            FilterChip(
                selected = producto == indice,
                onClick = { producto = indice },
                label = { Text(pizza.nombre) }
            )
        }
    }
    OutlinedTextField(cantidad, { cantidad = it }, label = { Text("Cantidad") }, modifier = Modifier.fillMaxWidth())
    Button(
        onClick = { modelo.registrarPedido(nombre, correo, telefono, zona, producto, cantidad) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Registrar pedido")
    }
}
