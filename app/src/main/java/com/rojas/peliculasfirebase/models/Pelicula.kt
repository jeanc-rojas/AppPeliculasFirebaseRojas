package com.rojas.peliculasfirebase.models

import com.google.firebase.firestore.DocumentId

data class Pelicula(
    @DocumentId val id: String = "",   // ID del documento en Firestore
    val titulo: String = "",
    val director: String = "",
    val genero: String = "",
    val anio: Int = 0,
    val calificacion: Int = 0,
    val userId: String = "",           // dueño del registro
    val createdAt: Long = 0L
)
