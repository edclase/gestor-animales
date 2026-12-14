package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.model.ResumenDia
import com.sosanimales.app.domain.repository.AlimentacionRepository
import com.sosanimales.app.domain.repository.CuidadoRepository
import com.sosanimales.app.domain.repository.PaseoRepository
import com.sosanimales.app.domain.repository.SaludRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

/**
 * Resumen del dashboard. Se recalcula solo cada vez que cambia algo
 * (por ejemplo, al marcar un paseo baja el número de pendientes).
 */
class GetResumenDiaUseCase(
    private val paseos: PaseoRepository,
    private val alimentacion: AlimentacionRepository,
    private val cuidados: CuidadoRepository,
    private val salud: SaludRepository,
    private val hoy: () -> LocalDate = LocalDate::now
) {

    operator fun invoke(): Flow<ResumenDia> = combine(
        paseos.observarPaseos(),
        alimentacion.observarComidas(),
        cuidados.observarCuidados(),
        salud.observarVacunasProximas()
    ) { listaPaseos, comidas, tareas, vacunas ->
        val fecha = hoy()
        val dentroDeUnaSemana = fecha.plusDays(DIAS_AVISO_VACUNA)
        ResumenDia(
            paseosPendientes = listaPaseos.count { !it.completado },
            paseosTotales = listaPaseos.size,
            vacunasEstaSemana = vacunas.count { !it.fecha.isAfter(dentroDeUnaSemana) },
            comidasPendientes = comidas.count { !it.dada },
            cuidadosPendientes = tareas.count { !it.hecha && !it.fecha.isAfter(fecha) }
        )
    }

    companion object {
        const val DIAS_AVISO_VACUNA = 7L
    }
}
