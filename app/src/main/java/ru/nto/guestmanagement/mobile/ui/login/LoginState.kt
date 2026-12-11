package ru.nto.guestmanagement.mobile.ui.login

private val codeFormat = Regex("[A-Za-z0-9]{4}")

internal enum class LoginPhase {
    CHECKING_SESSION, READY, SUBMITTING, LOGGED_IN
}

internal data class LoginState(
    val code: String = "",
    val phase: LoginPhase = LoginPhase.CHECKING_SESSION,
    val error: Int? = null,
    val sessionExpired: Boolean = false,
) {
    val canSubmit: Boolean
        get() = phase == LoginPhase.READY && codeFormat.matches(code)
}
