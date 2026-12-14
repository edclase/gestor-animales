package com.sosanimales.app.data.repository

import com.sosanimales.app.domain.model.Adopcion
import com.sosanimales.app.domain.model.Alimento
import com.sosanimales.app.domain.model.Animal
import com.sosanimales.app.domain.model.AnimalDetalle
import com.sosanimales.app.domain.model.AppError
import com.sosanimales.app.domain.model.Chip
import com.sosanimales.app.domain.model.Cita
import com.sosanimales.app.domain.model.NuevaCita
import com.sosanimales.app.domain.model.NuevoUsuario
import com.sosanimales.app.domain.model.TipoCita
import com.sosanimales.app.domain.model.Usuario
import com.sosanimales.app.domain.model.VacunaAplicada
import com.sosanimales.app.domain.model.Veterinario
import com.sosanimales.app.domain.repository.AdopcionRepository
import com.sosanimales.app.domain.repository.AnimalRepository
import com.sosanimales.app.domain.repository.CitaRepository
import com.sosanimales.app.domain.repository.UsuarioRepository
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

/**
 * Datos de prueba en memoria para usar la app sin la API (BuildConfig.USE_FAKE_API = true).
 * Imita las reglas del servidor: 404 si algo no existe y 409 en adopciones y citas repetidas.
 */
class FakeRepository : AnimalRepository, UsuarioRepository, CitaRepository, AdopcionRepository {

    private val retardo = 600L

    private val chips = mutableMapOf(
        11111111 to Chip(11111111, "Toby", "Ana García", 12345678, true),
        22222222 to Chip(22222222, "Luna", "Protectora SOS", 87654321, false)
    )

    private val animales = mutableListOf(
        Animal(1, "Toby", true, null, null, 11111111, false),
        Animal(2, "Luna", true, "Pollo", "Apoquel 16 mg", 22222222, false),
        Animal(3, "Rocky", false, null, "Antiparasitario mensual", null, false),
        Animal(4, "Nala", false, "Polen", null, null, true),
        Animal(5, "Thor", false, null, null, null, false)
    )

    private val alimentos = mapOf(
        1 to listOf(Alimento("Pienso", "Pienso adulto de cordero", "Mediano")),
        2 to listOf(
            Alimento("Pienso", "Pienso hipoalergénico de salmón", "Pequeño"),
            Alimento("Húmedo", "Lata de pescado", "Pequeño")
        ),
        3 to listOf(Alimento("Pienso", "Pienso cachorro", "Grande"))
    )

    private val vacunas = mapOf(
        1 to listOf(
            VacunaAplicada(1, "Rabia", LocalDate.of(2026, 3, 10), 1),
            VacunaAplicada(2, "Moquillo", LocalDate.of(2026, 4, 2), 2)
        ),
        2 to listOf(VacunaAplicada(1, "Rabia", LocalDate.of(2025, 11, 20), 1)),
        4 to listOf(VacunaAplicada(3, "Parvovirus", LocalDate.of(2026, 1, 15), 3))
    )

    private val usuarios = mutableListOf(
        Usuario(1, "Ana", "García López", 12345678, "Z", "C/ Mayor 1, Valencia", 600111222, "ana@example.com"),
        Usuario(2, "Luis", "Pérez Ruiz", 23456789, "D", "Av. del Puerto 20, Valencia", 611222333, "luis@example.com")
    )

    private val veterinarios = listOf(
        Veterinario(1001, "Dra. Marta Soler", "C/ Colón 5", "Clínica Colón", 963000111),
        Veterinario(1002, "Dr. Pablo Ferrer", "Av. Blasco Ibáñez 50", "Hospital Veterinario Turia", 963000222)
    )

    private val tiposCita = listOf(
        TipoCita("paseo", "Paseo con un voluntario"),
        TipoCita("ducha", "Baño y cepillado"),
        TipoCita("consulta", "Consulta veterinaria")
    )

    private val citas = mutableListOf(
        Cita(1, LocalDate.now().plusDays(2).atTime(LocalTime.of(10, 0)), 30, 1, 1, "paseo", 1001)
    )

    override suspend fun getAnimales(adoptado: Boolean?): Result<List<Animal>> {
        delay(retardo)
        return Result.success(animales.filter { adoptado == null || it.adoptado == adoptado })
    }

    override suspend fun getAnimal(idA: Int): Result<AnimalDetalle> {
        delay(retardo)
        val animal = animales.find { it.idA == idA }
            ?: return Result.failure(AppError.NoEncontrado("No existe el animal $idA"))
        return Result.success(
            AnimalDetalle(
                animal = animal,
                chip = animal.nChip?.let { chips[it] },
                alimentos = alimentos[idA].orEmpty(),
                vacunas = vacunas[idA].orEmpty()
            )
        )
    }

    override suspend fun getUsuarios(): Result<List<Usuario>> {
        delay(retardo)
        return Result.success(usuarios.toList())
    }

    override suspend fun crearUsuario(usuario: NuevoUsuario): Result<Usuario> {
        delay(retardo)
        if (usuarios.any { it.dni == usuario.dni }) {
            return Result.failure(AppError.Conflicto("Ya hay un usuario con ese DNI"))
        }
        val nuevo = Usuario(
            idU = (usuarios.maxOfOrNull { it.idU } ?: 0) + 1,
            nombre = usuario.nombre,
            apellidos = usuario.apellidos,
            dni = usuario.dni,
            letraDni = usuario.letraDni.uppercase(),
            direccion = usuario.direccion,
            telefono = usuario.telefono,
            correo = usuario.correo
        )
        usuarios += nuevo
        return Result.success(nuevo)
    }

    override suspend fun getTiposCita(): Result<List<TipoCita>> {
        delay(retardo)
        return Result.success(tiposCita)
    }

    override suspend fun getVeterinarios(): Result<List<Veterinario>> {
        delay(retardo)
        return Result.success(veterinarios)
    }

    override suspend fun getCitas(idU: Int?, idA: Int?): Result<List<Cita>> {
        delay(retardo)
        return Result.success(
            citas.filter { (idU == null || it.idU == idU) && (idA == null || it.idA == idA) }
                .sortedBy { it.fechaHora }
        )
    }

    override suspend fun crearCita(cita: NuevaCita): Result<Cita> {
        delay(retardo)
        when {
            usuarios.none { it.idU == cita.idU } -> return Result.failure(AppError.NoEncontrado("No existe el usuario"))
            animales.none { it.idA == cita.idA } -> return Result.failure(AppError.NoEncontrado("No existe el animal"))
            veterinarios.none { it.mV == cita.mV } -> return Result.failure(AppError.NoEncontrado("No existe el veterinario"))
            tiposCita.none { it.tipoCita == cita.tipoCita } -> return Result.failure(AppError.NoEncontrado("No existe ese tipo de cita"))
            citas.any { it.idA == cita.idA && it.fechaHora == cita.fechaHora } ->
                return Result.failure(AppError.Conflicto("Ese animal ya tiene una cita a esa hora"))
        }
        val nueva = Cita(
            id = (citas.maxOfOrNull { it.id } ?: 0) + 1,
            fechaHora = cita.fechaHora,
            duracionMin = cita.duracionMin,
            idU = cita.idU,
            idA = cita.idA,
            tipoCita = cita.tipoCita,
            mV = cita.mV
        )
        citas += nueva
        return Result.success(nueva)
    }

    override suspend fun adoptar(idU: Int, idA: Int, fecha: LocalDate): Result<Adopcion> {
        delay(retardo)
        if (usuarios.none { it.idU == idU }) return Result.failure(AppError.NoEncontrado("No existe el usuario"))
        val indice = animales.indexOfFirst { it.idA == idA }
        if (indice < 0) return Result.failure(AppError.NoEncontrado("No existe el animal"))
        if (animales[indice].adoptado) return Result.failure(AppError.Conflicto("Este animal ya está adoptado"))
        animales[indice] = animales[indice].copy(adoptado = true)
        return Result.success(Adopcion(idU, idA, fecha))
    }
}
