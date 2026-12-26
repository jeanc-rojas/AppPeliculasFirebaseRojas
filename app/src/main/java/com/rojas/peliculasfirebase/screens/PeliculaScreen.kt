package com.rojas.peliculasfirebase.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rojas.peliculasfirebase.components.PeliculaCard
import com.rojas.peliculasfirebase.components.PeliculaDialog
import com.rojas.peliculasfirebase.models.Pelicula
import com.rojas.peliculasfirebase.viewmodel.PeliculaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeliculaScreen(
    correo: String,
    vm: PeliculaViewModel = viewModel(),
    onSalir: () -> Unit
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    var mostrarDialogo by remember { mutableStateOf(false) }
    var enEdicion by remember { mutableStateOf<Pelicula?>(null) }
    var porEliminar by remember { mutableStateOf<Pelicula?>(null) }

    LaunchedEffect(correo) { vm.observar() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Películas") },
                actions = {
                    TextButton(onClick = { vm.detener(); onSalir() }) { Text("Salir") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { enEdicion = null; mostrarDialogo = true }) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { margen ->
        Column(Modifier.fillMaxSize().padding(margen).padding(horizontal = 16.dp)) {
            Text("Usuario: $correo")
            estado.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = vm::limpiarError) { Text("Cerrar aviso") }
            }
            when {
                estado.cargando -> CircularProgressIndicator(Modifier.padding(16.dp))
                estado.peliculas.isEmpty() ->
                    Text("Aún no tienes películas.", Modifier.padding(vertical = 16.dp))
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp)
                ) {
                    items(estado.peliculas, key = { it.id }) { p ->
                        PeliculaCard(
                            p,
                            onEditar = { enEdicion = p; mostrarDialogo = true },
                            onEliminar = { porEliminar = p }
                        )
                    }
                }
            }
        }
    }

    if (mostrarDialogo) {
        PeliculaDialog(enEdicion, onCerrar = { mostrarDialogo = false }) { t, d, g, a, c ->
            vm.guardar(enEdicion, t, d, g, a, c)
        }
    }

    porEliminar?.let { p ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar película") },
            text = { Text("¿Deseas eliminar \"${p.titulo}\"?") },
            confirmButton = {
                TextButton(onClick = { vm.eliminar(p); porEliminar = null }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}
