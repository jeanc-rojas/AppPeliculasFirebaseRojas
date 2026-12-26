package com.rojas.peliculasfirebase.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.rojas.peliculasfirebase.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val correoSesion: String? = null,   // null = sin sesión
    val cargando: Boolean = false,
    val error: String? = null
)

class AuthViewModel(private val repo: AuthRepository = AuthRepository()) : ViewModel() {

    private val _estado = MutableStateFlow(AuthUiState(correoSesion = repo.usuarioActual?.email))
    val estado = _estado.asStateFlow()

    fun iniciarSesion(correo: String, clave: String) {
        val email = correo.trim()
        val error = validarCorreo(email)
            ?: if (clave.isEmpty()) "Ingresa tu contraseña" else null
        if (error != null) return mostrarError(error)
        ejecutar { repo.iniciarSesion(email, clave) }
    }

    fun registrar(correo: String, clave: String, confirmacion: String) {
        val email = correo.trim()
        val error = validarCorreo(email) ?: when {
            clave.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
            clave != confirmacion -> "Las contraseñas no coinciden"
            else -> null
        }
        if (error != null) return mostrarError(error)
        ejecutar { repo.registrar(email, clave) }
    }

    fun cerrarSesion() {
        repo.cerrarSesion()
        _estado.value = AuthUiState()
    }

    fun limpiarError() = _estado.update { it.copy(error = null) }

    private fun validarCorreo(correo: String) =
        if (Patterns.EMAIL_ADDRESS.matcher(correo).matches()) null else "Correo no válido"

    private fun mostrarError(mensaje: String) {
        _estado.update { it.copy(error = mensaje) }
    }

    private fun ejecutar(accion: suspend () -> Unit) {
        if (_estado.value.cargando) return   // evita envíos dobles
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                accion()
                _estado.value = AuthUiState(correoSesion = repo.usuarioActual?.email)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.update { it.copy(cargando = false, error = traducir(e)) }
            }
        }
    }

    private fun traducir(e: Exception) = when (e) {
        is FirebaseAuthUserCollisionException -> "Ese correo ya está registrado"
        is FirebaseAuthInvalidUserException,
        is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos"
        is FirebaseNetworkException -> "Sin conexión a internet"
        else -> "No se pudo completar la operación"
    }
}
