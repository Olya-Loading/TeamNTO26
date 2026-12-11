package ru.nto.guestmanagement.mobile.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.data.ApiResult
import ru.nto.guestmanagement.mobile.data.RequestsApi
import ru.nto.guestmanagement.mobile.di.AppContainer
import java.io.IOException

internal class LoginViewModel(
    container: AppContainer,
    sessionExpired: Boolean,
) : ViewModel() {

    private val api = RequestsApi(container.httpClient)
    private val session = container.session

    var state by mutableStateOf(LoginState(sessionExpired = sessionExpired))
        private set

    init {
        if (sessionExpired) {
            state = state.copy(phase = LoginPhase.READY)
        } else {
            viewModelScope.launch {
                try {
                    val savedCode = session.current()

                    if (savedCode.isNullOrBlank()) {
                        state = state.copy(phase = LoginPhase.READY)
                    } else {
                        state = state.copy(phase = LoginPhase.LOGGED_IN)
                    }
                } catch (_: IOException) {
                    state = state.copy(
                        phase = LoginPhase.READY,
                        error = R.string.login_error_other,
                    )
                }
            }
        }
    }

    fun changeCode(code: String) {
        if (state.phase != LoginPhase.READY || code == state.code) {
            return
        }

        state = state.copy(
            code = code,
            error = null,
            sessionExpired = false,
        )
    }

    fun submit() {
        if (!state.canSubmit) {
            return
        }

        val code = state.code

        state = state.copy(
            phase = LoginPhase.SUBMITTING,
            error = null,
            sessionExpired = false,
        )

        viewModelScope.launch {
            try {
                val result = api.auth(code)

                when (result) {
                    is ApiResult.Success -> {
                        session.save(code)

                        state = state.copy(phase = LoginPhase.LOGGED_IN)
                    }

                    ApiResult.Unauthorized -> {
                        state = state.copy(
                            phase = LoginPhase.READY,
                            error = R.string.login_error_unknown_code,
                        )
                    }

                    else -> {
                        state = state.copy(
                            phase = LoginPhase.READY,
                            error = R.string.login_error_other,
                        )
                    }
                }
            } catch (_: IOException) {
                state = state.copy(
                    phase = LoginPhase.READY,
                    error = R.string.login_error_other,
                )
            }
        }
    }
}