package com.example.restoria.auth

import kotlinx.coroutines.delay

sealed class AuthResult {
    data object Success : AuthResult()
    data class Failure(val message: String) : AuthResult()
}

class AuthRepository {

    private val accounts = mutableMapOf<String, Account>()

    private data class Account(val name: String, val password: String)

    suspend fun login(email: String, password: String): AuthResult {
        delay(600)
        val account = accounts[email.trim().lowercase()]
            ?: return AuthResult.Failure("Nie znaleziono konta o takim adresie e-mail")
        return if (account.password == password) AuthResult.Success
        else AuthResult.Failure("Nieprawidłowe hasło")
    }

    suspend fun register(name: String, email: String, password: String): AuthResult {
        delay(600)
        val key = email.trim().lowercase()
        if (accounts.containsKey(key)) {
            return AuthResult.Failure("Konto z tym adresem e-mail już istnieje")
        }
        accounts[key] = Account(name.trim(), password)
        return AuthResult.Success
    }
}