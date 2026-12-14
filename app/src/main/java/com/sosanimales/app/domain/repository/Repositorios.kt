package com.sosanimales.app.domain.repository

import com.sosanimales.app.domain.model.Adopcion
import com.sosanimales.app.domain.model.Animal
import com.sosanimales.app.domain.model.AnimalDetalle
import com.sosanimales.app.domain.model.Cita
import com.sosanimales.app.domain.model.NuevaCita
import com.sosanimales.app.domain.model.NuevoUsuario
import com.sosanimales.app.domain.model.TipoCita
import com.sosanimales.app.domain.model.Usuario
import com.sosanimales.app.domain.model.Veterinario
import java.time.LocalDate

// En todos los repositorios los fallos llegan como Result.failure con un AppError dentro.

interface AnimalRepository {
    /** [adoptado] a null devuelve todos. */
    suspend fun getAnimales(adoptado: Boolean?): Result<List<Animal>>
    suspend fun getAnimal(idA: Int): Result<AnimalDetalle>
}

interface UsuarioRepository {
    suspend fun getUsuarios(): Result<List<Usuario>>
    suspend fun crearUsuario(usuario: NuevoUsuario): Result<Usuario>
}

interface CitaRepository {
    suspend fun getTiposCita(): Result<List<TipoCita>>
    suspend fun getVeterinarios(): Result<List<Veterinario>>
    suspend fun getCitas(idU: Int? = null, idA: Int? = null): Result<List<Cita>>
    suspend fun crearCita(cita: NuevaCita): Result<Cita>
}

interface AdopcionRepository {
    suspend fun adoptar(idU: Int, idA: Int, fecha: LocalDate): Result<Adopcion>
}
