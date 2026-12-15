package com.example.restoria.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

data class LoginState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val formError: String? = null,
    val loading: Boolean = false
)

data class RegisterState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val repeatPassword: String = "",
    val accepted: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val repeatError: String? = null,
    val termsError: String? = null,
    val formError: String? = null,
    val loading: Boolean = false
)

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    var login by mutableStateOf(LoginState())
        private set

    var register by mutableStateOf(RegisterState())
        private set

    var loggedIn by mutableStateOf(false)
        private set

    fun onLoginEmail(value: String) {
        login = login.copy(email = value.take(AuthValidation.EMAIL_MAX), emailError = null, formError = null)
    }

    fun onLoginPassword(value: String) {
        login = login.copy(password = value.take(AuthValidation.PASSWORD_MAX), passwordError = null, formError = null)
    }

    fun submitLogin(onSuccess: () -> Unit) {
        val emailError = AuthValidation.email(login.email)
        val passwordError = AuthValidation.loginPassword(login.password)
        login = login.copy(emailError = emailError, passwordError = passwordError, formError = null)
        if (emailError != null || passwordError != null) return

        viewModelScope.launch {
            login = login.copy(loading = true)
            when (val result = repository.login(login.email, login.password)) {
                is AuthResult.Success -> {
                    loggedIn = true
                    login = login.copy(loading = false)
                    onSuccess()
                }
                is AuthResult.Failure -> {
                    login = login.copy(loading = false, formError = result.message)
                }
            }
        }
    }


    fun onRegisterName(value: String) {
        register = register.copy(name = value.take(AuthValidation.NAME_MAX), nameError = null, formError = null)
    }

    fun onRegisterEmail(value: String) {
        register = register.copy(email = value.take(AuthValidation.EMAIL_MAX), emailError = null, formError = null)
    }

    fun onRegisterPassword(value: String) {
        register = register.copy(password = value.take(AuthValidation.PASSWORD_MAX), passwordError = null, formError = null)
    }

    fun onRegisterRepeat(value: String) {
        register = register.copy(repeatPassword = value.take(AuthValidation.PASSWORD_MAX), repeatError = null, formError = null)
    }

    fun onRegisterAccepted(value: Boolean) {
        register = register.copy(accepted = value, termsError = null, formError = null)
    }

    fun submitRegister(onSuccess: () -> Unit) {
        val r = register
        val nameError = AuthValidation.name(r.name)
        val emailError = AuthValidation.email(r.email)
        val passwordError = AuthValidation.newPassword(r.password)
        val repeatError = AuthValidation.repeatPassword(r.password, r.repeatPassword)
        val termsError = AuthValidation.terms(r.accepted)

        register = r.copy(
            nameError = nameError,
            emailError = emailError,
            passwordError = passwordError,
            repeatError = repeatError,
            termsError = termsError,
            formError = null
        )
        if (listOf(nameError, emailError, passwordError, repeatError, termsError).any { it != null }) return

        viewModelScope.launch {
            register = register.copy(loading = true)
            when (val result = repository.register(r.name, r.email, r.password)) {
                is AuthResult.Success -> {
                    loggedIn = true
                    register = register.copy(loading = false)
                    onSuccess()
                }
                is AuthResult.Failure -> {
                    register = register.copy(loading = false, formError = result.message)
                }
            }
        }
    }

    fun logout() {
        loggedIn = false
        login = LoginState()
        register = RegisterState()
    }
}