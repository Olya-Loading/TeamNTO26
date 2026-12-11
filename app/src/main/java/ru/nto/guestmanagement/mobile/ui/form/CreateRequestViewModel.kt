package ru.nto.guestmanagement.mobile.ui.form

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

internal class CreateRequestViewModel(container: AppContainer) : ViewModel() {

    private val api = RequestsApi(container.httpClient)
    private val session = container.session
    private val timeProvider = container.timeProvider
    private val fieldsEditedWhileSending = mutableSetOf<FormField>()

    var state by mutableStateOf(FormState())
        private set

    fun changeField(field: FormField, value: String) {
        if (value == state.input(field)) {
            return
        }

        if (state.isLoading) {
            fieldsEditedWhileSending.add(field)
        }

        val inputs = state.inputs.toMutableMap()
        inputs[field] = value

        val serverErrors = state.serverErrors.toMutableMap()
        serverErrors.remove(field)

        val updated = state.copy(
            inputs = inputs,
            serverErrors = serverErrors,
            commonError = null,
        )

        if (updated.hasSubmitted) {
            val validation = validateForm(updated, timeProvider.now())

            state = updated.copy(clientErrors = validation.errors)
        } else {
            state = updated
        }
    }

    fun submit() {
        if (state.isLoading || state.destination != null) {
            return
        }

        val validation = validateForm(state, timeProvider.now())
        val body = validation.body

        state = state.copy(
            clientErrors = validation.errors,
            commonError = null,
            hasSubmitted = true,
            isLoading = body != null,
        )

        if (body == null) {
            return
        }

        fieldsEditedWhileSending.clear()

        viewModelScope.launch {
            try {
                val code = session.current()

                val result = if (code == null) {
                    ApiResult.Unauthorized
                } else {
                    api.create(code, body)
                }

                when (result) {
                    is ApiResult.Success -> {
                        state = state.copy(destination = FormDestination.CREATED)
                    }

                    ApiResult.Unauthorized -> {
                        session.clear()

                        state = state.copy(destination = FormDestination.SESSION_EXPIRED)
                    }

                    is ApiResult.FieldErrors -> {
                        val errors = state.serverErrors.toMutableMap()

                        for (field in FormField.entries) {
                            val key = field.serverKey

                            if (key == null || field in fieldsEditedWhileSending) {
                                continue
                            }

                            val message = result.errors[key]

                            if (message != null) {
                                errors[field] = message
                            }
                        }

                        state = state.copy(serverErrors = errors)
                    }

                    is ApiResult.Conflict -> {
                        state = state.copy(commonError = R.string.form_error_duplicate)
                    }

                    is ApiResult.Failure, ApiResult.Network -> {
                        state = state.copy(commonError = R.string.form_error_network)
                    }

                    ApiResult.NotFound -> {
                        state = state.copy(commonError = R.string.form_error_other)
                    }
                }
            } catch (_: IOException) {
                state = state.copy(commonError = R.string.form_error_network)
            } finally {
                state = state.copy(isLoading = false)
            }
        }
    }
}