package com.sosanimales.app.domain.repository

import com.sosanimales.app.domain.model.Comida
import com.sosanimales.app.domain.model.EventoHistorial
import com.sosanimales.app.domain.model.Medicacion
import com.sosanimales.app.domain.model.Paseo
import com.sosanimales.app.domain.model.ResumenDia
import com.sosanimales.app.domain.model.Sesion
import com.sosanimales.app.domain.model.TareaCuidado
import com.sosanimales.app.domain.model.VacunaProxima
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalTime

// Interfaces del gestor. Hoy solo tienen implementación fake (data/repository); cuando la API
// tenga estos endpoints se añade otra implementación y se cambia en di/AppContainer.
// Los observar*() emiten la lista actual y luego cada cambio; si falla la carga, el Flow lanza un AppError.

interface AuthRepository {
    val sesion: StateFlow<Sesion?>
    suspend fun login(correo: String, contrasena: String): Result<Sesion>
    suspend fun logout()
}

interface PaseoRepository {
    fun observarPaseos(): Flow<List<Paseo>>
    suspend fun marcarPaseo(id: Int, completado: Boolean): Result<Paseo>
}

interface AlimentacionRepository {
    fun observarComidas(): Flow<List<Comida>>
    suspend fun marcarComida(id: Int, dada: Boolean): Result<Comida>
    suspend fun registrarComida(nombreAnimal: String, alimento: String, gramos: Int, hora: LocalTime): Result<Comida>
}

interface CuidadoRepository {
    fun observarCuidados(): Flow<List<TareaCuidado>>
    suspend fun marcarCuidado(id: Int, hecha: Boolean): Result<TareaCuidado>
}

interface SaludRepository {
    suspend fun vacunasProximas(): Result<List<VacunaProxima>>
    suspend fun medicacionActiva(): Result<List<Medicacion>>
}

interface HistorialRepository {
    fun observarHistorial(): Flow<List<EventoHistorial>>
}

interface ResumenRepository {
    fun observarResumen(): Flow<ResumenDia>
}
