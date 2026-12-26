package com.rojas.peliculasfirebase.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AuthRepository(private val auth: FirebaseAuth = FirebaseAuth.getInstance()) {

    val usuarioActual get() = auth.currentUser

    suspend fun registrar(correo: String, clave: String) {
        auth.createUserWithEmailAndPassword(correo, clave).await()
    }

    suspend fun iniciarSesion(correo: String, clave: String) {
        auth.signInWithEmailAndPassword(correo, clave).await()
    }

    fun cerrarSesion() = auth.signOut()
}
