package com.rojas.peliculasfirebase.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.tasks.Task
import com.rojas.peliculasfirebase.models.Pelicula
import com.rojas.peliculasfirebase.repository.PeliculaRepository
import java.util.Calendar
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PeliculaUiState(
    val peliculas: List<Pelicula> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

class PeliculaViewModel(
    private val repo: PeliculaRepository = PeliculaRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(PeliculaUiState())
    val estado = _estado.asStateFlow()
    private var escucha: Job? = null
    private var uidActual: String? = null

    fun observar() {
        val uid = repo.uid ?: return
        if (uid == uidActual && escucha?.isActive == true) return
        detener()
        uidActual = uid
        _estado.value = PeliculaUiState(cargando = true)
        escucha = viewModelScope.launch {
            repo.observar(uid)
                .catch { mostrarError("No se pudieron cargar las películas") }
                .collect { lista ->
                    _estado.update {
                        it.copy(peliculas = lista.sortedByDescending { p -> p.createdAt }, cargando = false)
                    }
                }
        }
    }

    // Al cerrar sesión: corta la escucha y borra los datos en pantalla
    fun detener() {
        escucha?.cancel()
        uidActual = null
        _estado.value = PeliculaUiState()
    }

    // Devuelve un mensaje si hay datos inválidos; null si se envió
    fun guardar(
        original: Pelicula?, titulo: String, director: String,
        genero: String, anio: String, calificacion: String
    ): String? {
        val uid = repo.uid ?: return "La sesión ha terminado"
        val textos = listOf(titulo, director, genero).map { it.trim() }
        val valorAnio = anio.trim().toIntOrNull()
        val nota = calificacion.trim().toIntOrNull()
        val anioMaximo = Calendar.getInstance().get(Calendar.YEAR)

        if (textos.any { it.isEmpty() } || anio.isBlank() || calificacion.isBlank())
            return "Todos los campos son obligatorios"
        if (textos.any { it.length > 100 }) return "Máximo 100 caracteres por texto"
        if (valorAnio == null || valorAnio !in 1888..anioMaximo)
            return "El año debe estar entre 1888 y $anioMaximo"
        if (nota == null || nota !in 1..10) return "La calificación debe ser de 1 a 10"

        val pelicula = (original ?: Pelicula(userId = uid, createdAt = System.currentTimeMillis()))
            .copy(
                titulo = textos[0], director = textos[1], genero = textos[2],
                anio = valorAnio, calificacion = nota
            )
        vigilar(if (original == null) repo.crear(pelicula) else repo.actualizar(pelicula))
        return null
    }

    fun eliminar(pelicula: Pelicula) = vigilar(repo.eliminar(pelicula.id))

    fun limpiarError() = _estado.update { it.copy(error = null) }

    private fun vigilar(tarea: Task<*>) {
        tarea.addOnFailureListener { mostrarError("No se pudo completar la operación") }
    }

    private fun mostrarError(mensaje: String) {
        _estado.update { it.copy(error = mensaje, cargando = false) }
    }
}
