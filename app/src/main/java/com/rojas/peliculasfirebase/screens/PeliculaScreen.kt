package com.rojas.peliculasfirebase.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PeliculaScreen(correo: String, onSalir: () -> Unit) {
    Scaffold { margen ->
        Column(Modifier.padding(margen).padding(24.dp)) {
            Text("Mis Películas", style = MaterialTheme.typography.headlineMedium)
            Text("Usuario: $correo")
            Button(onClick = onSalir) { Text("Salir") }
        }
    }
}
