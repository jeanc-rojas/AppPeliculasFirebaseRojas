package com.rojas.peliculasfirebase.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rojas.peliculasfirebase.models.Pelicula

@Composable
fun PeliculaCard(p: Pelicula, onEditar: () -> Unit, onEliminar: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(p.titulo, style = MaterialTheme.typography.titleLarge)
            Text("Director: ${p.director}")
            Text("Género: ${p.genero}")
            Text("Año: ${p.anio}")
            Text("Calificación: ${p.calificacion}")
            Row {
                TextButton(onClick = onEditar) { Text("Editar") }
                TextButton(onClick = onEliminar) { Text("Eliminar") }
            }
        }
    }
}
