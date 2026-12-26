package com.rojas.peliculasfirebase.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.rojas.peliculasfirebase.models.Pelicula
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow

class PeliculaRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val coleccion = db.collection("peliculas")

    val uid get() = auth.currentUser?.uid

    // Leer en tiempo real, solo las películas del usuario
    fun observar(uid: String) = callbackFlow {
        val registro = coleccion.whereEqualTo("userId", uid)
            .addSnapshotListener { datos, error ->
                if (error != null) close(error)
                else if (datos != null) trySend(datos.toObjects(Pelicula::class.java))
            }
        awaitClose { registro.remove() }
    }

    fun crear(p: Pelicula) = coleccion.add(p)

    fun actualizar(p: Pelicula) = coleccion.document(p.id).set(p, SetOptions.merge())

    fun eliminar(id: String) = coleccion.document(id).delete()
}
