package com.sosanimales.app.data.repository

import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Comida
import com.sosanimales.app.domain.model.EventoHistorial
import com.sosanimales.app.domain.model.Medicacion
import com.sosanimales.app.domain.model.Paseo
import com.sosanimales.app.domain.model.ResumenDia
import com.sosanimales.app.domain.model.TareaCuidado
import com.sosanimales.app.domain.model.TipoCuidado
import com.sosanimales.app.domain.model.TipoEvento
import com.sosanimales.app.domain.model.VacunaProxima
import com.sosanimales.app.domain.repository.AlimentacionRepository
import com.sosanimales.app.domain.repository.CuidadoRepository
import com.sosanimales.app.domain.repository.HistorialRepository
import com.sosanimales.app.domain.repository.PaseoRepository
import com.sosanimales.app.domain.repository.ResumenRepository
import com.sosanimales.app.domain.repository.SaludRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Datos de prueba en memoria del gestor. Comparte el estado entre secciones: marcar un paseo
 * cambia el resumen del dashboard y añade una entrada al historial.
 * [retardo] simula la red para ver los estados de carga.
 */
class FakeGestorRepository(
    private val retardo: Long = 700L,
    private val hoy: LocalDate = LocalDate.now()
) : PaseoRepository, AlimentacionRepository, CuidadoRepository, SaludRepository,
    HistorialRepository, ResumenRepository {

    private val paseos = MutableStateFlow(
        listOf(
            Paseo(1, 1, "Toby", LocalTime.of(8, 30), 30, "Marta", false),
            Paseo(2, 2, "Luna", LocalTime.of(9, 0), 20, "Marta", false),
            Paseo(3, 3, "Rocky", LocalTime.of(11, 0), 45, "Jorge", true),
            Paseo(4, 5, "Thor", LocalTime.of(12, 30), 30, "Jorge", false),
            Paseo(5, 1, "Toby", LocalTime.of(18, 0), 30, "Lucía", false),
            Paseo(6, 3, "Rocky", LocalTime.of(19, 30), 20, "Lucía", false)
        )
    )

    private val comidas = MutableStateFlow(
        listOf(
            Comida(1, "Toby", LocalTime.of(8, 0), "Pienso adulto de cordero", 250, true),
            Comida(2, "Luna", LocalTime.of(8, 0), "Pienso hipoalergénico", 150, true),
            Comida(3, "Rocky", LocalTime.of(8, 15), "Pienso cachorro", 300, false),
            Comida(4, "Thor", LocalTime.of(14, 0), "Pienso adulto", 280, false),
            Comida(5, "Toby", LocalTime.of(20, 0), "Pienso adulto de cordero", 250, false),
            Comida(6, "Luna", LocalTime.of(20, 0), "Lata de pescado", 120, false)
        )
    )

    private val cuidados = MutableStateFlow(
        listOf(
            TareaCuidado(1, "Rocky", TipoCuidado.DUCHA, hoy, false),
            TareaCuidado(2, "Luna", TipoCuidado.CEPILLADO, hoy, true),
            TareaCuidado(3, "Thor", TipoCuidado.UNAS, hoy, false),
            TareaCuidado(4, "Toby", TipoCuidado.OIDOS, hoy.plusDays(1), false),
            TareaCuidado(5, "Thor", TipoCuidado.DUCHA, hoy.plusDays(2), false)
        )
    )

    private val vacunas = listOf(
        VacunaProxima("Luna", "Rabia (refuerzo)", hoy.plusDays(3), 2),
        VacunaProxima("Rocky", "Moquillo", hoy.plusDays(6), 1),
        VacunaProxima("Thor", "Parvovirus", hoy.plusDays(12), 3),
        VacunaProxima("Toby", "Leptospirosis", hoy.plusDays(25), 1)
    )

    private val medicacion = listOf(
        Medicacion("Luna", "Apoquel 16 mg", "1 comprimido cada 24 h con la cena", hoy.plusDays(10)),
        Medicacion("Rocky", "Antiparasitario", "1 pipeta al mes", null),
        Medicacion("Thor", "Omeprazol 10 mg", "En ayunas por la mañana", hoy.plusDays(4))
    )

    private val historial = MutableStateFlow(
        listOf(
            EventoHistorial(hoy.atTime(11, 45), TipoEvento.PASEO, "Paseo de Rocky completado (45 min)"),
            EventoHistorial(hoy.atTime(9, 10), TipoEvento.CUIDADO, "Cepillado de Luna"),
            EventoHistorial(hoy.atTime(8, 0), TipoEvento.COMIDA, "Desayuno de Toby y Luna"),
            EventoHistorial(hoy.minusDays(1).atTime(17, 0), TipoEvento.CITA, "Consulta veterinaria de Thor"),
            EventoHistorial(hoy.minusDays(1).atTime(10, 30), TipoEvento.SALUD, "Vacuna de la rabia a Toby"),
            EventoHistorial(hoy.minusDays(3).atTime(12, 0), TipoEvento.ANIMAL, "Ingreso de Thor en la protectora")
        )
    )

    override fun observarPaseos(): Flow<List<Paseo>> = paseos.onStart { delay(retardo) }

    override suspend fun marcarPaseo(id: Int, completado: Boolean): Result<Paseo> {
        delay(retardo / 3)
        val paseo = paseos.value.find { it.id == id } ?: return Result.failure(AppError.NoEncontrado("No existe el paseo"))
        val nuevo = paseo.copy(completado = completado)
        paseos.update { lista -> lista.map { if (it.id == id) nuevo else it } }
        if (completado) registrar(TipoEvento.PASEO, "Paseo de ${paseo.nombreAnimal} completado (${paseo.duracionMin} min)")
        return Result.success(nuevo)
    }

    override fun observarComidas(): Flow<List<Comida>> = comidas.onStart { delay(retardo) }

    override suspend fun marcarComida(id: Int, dada: Boolean): Result<Comida> {
        delay(retardo / 3)
        val comida = comidas.value.find { it.id == id } ?: return Result.failure(AppError.NoEncontrado("No existe la comida"))
        val nueva = comida.copy(dada = dada)
        comidas.update { lista -> lista.map { if (it.id == id) nueva else it } }
        if (dada) registrar(TipoEvento.COMIDA, "Comida de ${comida.nombreAnimal}: ${comida.alimento}")
        return Result.success(nueva)
    }

    override suspend fun registrarComida(nombreAnimal: String, alimento: String, gramos: Int, hora: LocalTime): Result<Comida> {
        delay(retardo)
        val nueva = Comida(
            id = (comidas.value.maxOfOrNull { it.id } ?: 0) + 1,
            nombreAnimal = nombreAnimal,
            hora = hora,
            alimento = alimento,
            cantidadGramos = gramos,
            dada = false
        )
        comidas.update { (it + nueva).sortedBy { c -> c.hora } }
        registrar(TipoEvento.COMIDA, "Comida programada para $nombreAnimal a las $hora")
        return Result.success(nueva)
    }

    override fun observarCuidados(): Flow<List<TareaCuidado>> = cuidados.onStart { delay(retardo) }

    override suspend fun marcarCuidado(id: Int, hecha: Boolean): Result<TareaCuidado> {
        delay(retardo / 3)
        val tarea = cuidados.value.find { it.id == id } ?: return Result.failure(AppError.NoEncontrado("No existe la tarea"))
        val nueva = tarea.copy(hecha = hecha)
        cuidados.update { lista -> lista.map { if (it.id == id) nueva else it } }
        if (hecha) registrar(TipoEvento.CUIDADO, "${tarea.tipo.etiqueta} de ${tarea.nombreAnimal}")
        return Result.success(nueva)
    }

    override suspend fun vacunasProximas(): Result<List<VacunaProxima>> {
        delay(retardo)
        return Result.success(vacunas.sortedBy { it.fecha })
    }

    override suspend fun medicacionActiva(): Result<List<Medicacion>> {
        delay(retardo)
        return Result.success(medicacion)
    }

    override fun observarHistorial(): Flow<List<EventoHistorial>> = historial.onStart { delay(retardo) }

    override fun observarResumen(): Flow<ResumenDia> =
        combine(paseos, comidas, cuidados) { p, c, t ->
            ResumenDia(
                paseosPendientes = p.count { !it.completado },
                paseosTotales = p.size,
                vacunasProximas = vacunas.count { !it.fecha.isAfter(hoy.plusDays(7)) },
                comidasPendientes = c.count { !it.dada },
                cuidadosPendientes = t.count { !it.hecha && !it.fecha.isAfter(hoy) }
            )
        }.onStart { delay(retardo) }

    private fun registrar(tipo: TipoEvento, texto: String) {
        historial.update { listOf(EventoHistorial(LocalDateTime.now(), tipo, texto)) + it }
    }
}
