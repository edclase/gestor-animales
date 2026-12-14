package com.sosanimales.app.domain.repository

import com.sosanimales.app.domain.model.Animal
import com.sosanimales.app.domain.model.AnimalDetalle
import com.sosanimales.app.domain.model.Cita
import com.sosanimales.app.domain.model.Comida
import com.sosanimales.app.domain.model.EventoHistorial
import com.sosanimales.app.domain.model.Medicacion
import com.sosanimales.app.domain.model.NuevaCita
import com.sosanimales.app.domain.model.Paseo
import com.sosanimales.app.domain.model.Sesion
import com.sosanimales.app.domain.model.TareaCuidado
import com.sosanimales.app.domain.model.TipoCita
import com.sosanimales.app.domain.model.VacunaProxima
import com.sosanimales.app.domain.model.Veterinario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

// Contratos del dominio: dicen QUÉ datos hacen falta, no CÓMO se consiguen.
// Hoy los implementan los Fake* de data/repository (datos en memoria). Cuando esté la API,
// se añade otra implementación y solo cambia di/AppContainer.
//
// Convenciones:
// - Los fallos llegan como Result.failure(AppError).
// - observar*() devuelve un Flow que emite la lista actual y cada cambio posterior.

interface AuthRepository {
    val sesion: StateFlow<Sesion?>
    suspend fun login(correo: String, contrasena: String): Result<Sesion>
    suspend fun logout()
}

interface AnimalRepository {
    suspend fun getAnimales(adoptado: Boolean?): Result<List<Animal>>
    suspend fun getAnimal(idA: Int): Result<AnimalDetalle>
}

interface PaseoRepository {
    fun observarPaseos(): Flow<List<Paseo>>
    suspend fun marcarPaseo(id: Int, completado: Boolean): Result<Paseo>
}

interface AlimentacionRepository {
    fun observarComidas(): Flow<List<Comida>>
    suspend fun marcarComida(id: Int, dada: Boolean): Result<Comida>
    suspend fun registrarComida(comida: Comida): Result<Comida>
}

interface CuidadoRepository {
    fun observarCuidados(): Flow<List<TareaCuidado>>
    suspend fun marcarCuidado(id: Int, hecha: Boolean): Result<TareaCuidado>
}

interface SaludRepository {
    fun observarVacunasProximas(): Flow<List<VacunaProxima>>
    suspend fun getMedicacionActiva(): Result<List<Medicacion>>
}

interface CitaRepository {
    suspend fun getCitas(): Result<List<Cita>>
    suspend fun getTiposCita(): Result<List<TipoCita>>
    suspend fun getVeterinarios(): Result<List<Veterinario>>
    suspend fun crearCita(cita: NuevaCita): Result<Cita>
}

interface HistorialRepository {
    fun observarHistorial(): Flow<List<EventoHistorial>>
    suspend fun registrar(evento: EventoHistorial)
}
