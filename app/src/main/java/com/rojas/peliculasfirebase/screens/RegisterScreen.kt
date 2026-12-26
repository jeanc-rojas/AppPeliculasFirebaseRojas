package com.rojas.peliculasfirebase.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rojas.peliculasfirebase.components.CampoTexto
import com.rojas.peliculasfirebase.viewmodel.AuthUiState

@Composable
fun RegisterScreen(
    estado: AuthUiState,
    onRegistrar: (String, String, String) -> Unit,
    onVolver: () -> Unit
) {
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var confirmacion by remember { mutableStateOf("") }

    Scaffold { margen ->
        Column(
            modifier = Modifier.fillMaxSize().padding(margen).imePadding()
                .verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Registro", style = MaterialTheme.typography.headlineMedium)
            CampoTexto(correo, { correo = it }, "Correo")
            CampoTexto(clave, { clave = it }, "Contraseña", esClave = true)
            CampoTexto(confirmacion, { confirmacion = it }, "Confirmar contraseña", esClave = true)
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = { onRegistrar(correo, clave, confirmacion) },
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (estado.cargando) "Registrando..." else "Crear cuenta") }
            TextButton(onClick = onVolver, enabled = !estado.cargando) {
                Text("Ya tengo cuenta")
            }
        }
    }
}
