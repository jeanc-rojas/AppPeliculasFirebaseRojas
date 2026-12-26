package com.rojas.peliculasfirebase.screens

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rojas.peliculasfirebase.viewmodel.AuthViewModel

@Composable
fun AppNavigation(auth: AuthViewModel = viewModel()) {
    val estado by auth.estado.collectAsStateWithLifecycle()
    var enRegistro by rememberSaveable { mutableStateOf(false) }

    fun cambiarPantalla(registro: Boolean) {
        auth.limpiarError()
        enRegistro = registro
    }

    val correo = estado.correoSesion
    when {
        correo != null -> PeliculaScreen(correo) {
            enRegistro = false
            auth.cerrarSesion()
        }
        enRegistro -> {
            BackHandler { cambiarPantalla(false) }
            RegisterScreen(estado, auth::registrar) { cambiarPantalla(false) }
        }
        else -> LoginScreen(estado, auth::iniciarSesion) { cambiarPantalla(true) }
    }
}
