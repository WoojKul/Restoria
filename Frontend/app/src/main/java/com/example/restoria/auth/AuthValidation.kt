package com.example.restoria.auth

object AuthValidation {

    const val NAME_MAX = 40
    const val EMAIL_MAX = 100
    const val PASSWORD_MAX = 64

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun email(value: String): String? = when {
        value.isBlank() -> "Podaj adres e-mail"
        !emailRegex.matches(value.trim()) -> "Niepoprawny adres e-mail"
        else -> null
    }

    fun loginPassword(value: String): String? =
        if (value.isEmpty()) "Podaj hasło" else null

    fun name(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Podaj imię"
            v.length < 2 -> "Imię jest za krótkie"
            v.length > NAME_MAX -> "Imię może mieć maks. $NAME_MAX znaków"
            !v.all { it.isLetter() || it == ' ' || it == '-' || it == '\'' } ->
                "Imię może zawierać tylko litery"
            else -> null
        }
    }

    fun newPassword(value: String): String? = when {
        value.isEmpty() -> "Podaj hasło"
        value.length < 8 -> "Hasło musi mieć min. 8 znaków"
        value.none { it.isDigit() } -> "Hasło musi zawierać cyfrę"
        value.none { it.isUpperCase() } -> "Hasło musi zawierać wielką literę"
        else -> null
    }

    fun repeatPassword(password: String, repeat: String): String? = when {
        repeat.isEmpty() -> "Powtórz hasło"
        repeat != password -> "Hasła nie są takie same"
        else -> null
    }

    fun terms(accepted: Boolean): String? =
        if (accepted) null else "Zaakceptuj regulamin i politykę prywatności"
}