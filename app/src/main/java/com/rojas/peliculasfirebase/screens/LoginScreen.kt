package com.rojas.peliculasfirebase.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rojas.peliculasfirebase.components.CampoTexto
import com.rojas.peliculasfirebase.viewmodel.AuthUiState

@Composable
fun LoginScreen(
    estado: AuthUiState,
    onIngresar: (String, String) -> Unit,
    onIrRegistro: () -> Unit
) {
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }   // la clave no se persiste

    Scaffold(
        bottomBar = {
            Text(
                "Jean Carlos Rojas Jiménez - Sección C24R",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)
            )
        }
    ) { margen ->
        Column(
            modifier = Modifier.fillMaxSize().padding(margen).imePadding()
                .verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Iniciar Sesión", style = MaterialTheme.typography.headlineMedium)
            CampoTexto(correo, { correo = it }, "Correo")
            CampoTexto(clave, { clave = it }, "Contraseña", esClave = true)
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = { onIngresar(correo, clave) },
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (estado.cargando) "Ingresando..." else "Ingresar") }
            TextButton(onClick = onIrRegistro, enabled = !estado.cargando) {
                Text("¿No tienes cuenta? Registrarse")
            }
        }
    }
}