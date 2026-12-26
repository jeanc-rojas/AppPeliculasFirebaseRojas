package com.rojas.peliculasfirebase.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rojas.peliculasfirebase.models.Pelicula

@Composable
fun PeliculaDialog(
    pelicula: Pelicula?,   // null = nueva
    onCerrar: () -> Unit,
    onGuardar: (String, String, String, String, String) -> String?
) {
    var titulo by remember { mutableStateOf(pelicula?.titulo ?: "") }
    var director by remember { mutableStateOf(pelicula?.director ?: "") }
    var genero by remember { mutableStateOf(pelicula?.genero ?: "") }
    var anio by remember { mutableStateOf(pelicula?.anio?.toString() ?: "") }
    var nota by remember { mutableStateOf(pelicula?.calificacion?.toString() ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(if (pelicula == null) "Nueva película" else "Editar película") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Campo(titulo, "Título") { titulo = it }
                Campo(director, "Director") { director = it }
                Campo(genero, "Género") { genero = it }
                Campo(anio, "Año", KeyboardType.Number) { anio = it }
                Campo(nota, "Calificación (1-10)", KeyboardType.Number) { nota = it }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                error = onGuardar(titulo, director, genero, anio, nota)
                if (error == null) onCerrar()
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}

@Composable
private fun Campo(
    valor: String,
    etiqueta: String,
    teclado: KeyboardType = KeyboardType.Text,
    alCambiar: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = Modifier.fillMaxWidth()
    )
}
