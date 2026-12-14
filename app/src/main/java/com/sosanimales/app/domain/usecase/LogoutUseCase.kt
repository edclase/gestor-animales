package com.sosanimales.app.domain.usecase

import com.sosanimales.app.domain.repository.AuthRepository

class LogoutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.logout()
}
