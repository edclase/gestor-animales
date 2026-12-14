package com.sosanimales.app.data.repository

import com.sosanimales.app.domain.model.Medicacion
import com.sosanimales.app.domain.model.VacunaProxima
import com.sosanimales.app.domain.repository.SaludRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onStart
import java.time.LocalDate

class FakeSaludRepository(hoy: LocalDate = LocalDate.now()) : SaludRepository {

    private val vacunas = MutableStateFlow(
        listOf(
            VacunaProxima("Luna", "Rabia (refuerzo)", hoy.plusDays(3), 2),
            VacunaProxima("Rocky", "Moquillo", hoy.plusDays(6), 1),
            VacunaProxima("Thor", "Parvovirus", hoy.plusDays(12), 3),
            VacunaProxima("Toby", "Leptospirosis", hoy.plusDays(25), 1)
        )
    )

    private val medicacion: List<Medicacion> = listOf(
        Medicacion("Luna", "Apoquel 16 mg", "1 comprimido cada 24 h con la cena", hoy.plusDays(10)),
        Medicacion("Rocky", "Antiparasitario", "1 pipeta al mes", null),
        Medicacion("Thor", "Omeprazol 10 mg", "En ayunas por la mañana", hoy.plusDays(4))
    )

    override fun observarVacunasProximas(): Flow<List<VacunaProxima>> = vacunas.onStart { delay(DatosFake.RETARDO_MS) }

    override suspend fun getMedicacionActiva(): Result<List<Medicacion>> {
        delay(DatosFake.RETARDO_CORTO_MS)
        return Result.success(medicacion)
    }
}
