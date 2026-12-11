package ru.nto.guestmanagement.mobile.ui.details

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.data.ApiResult
import ru.nto.guestmanagement.mobile.data.RequestStatus
import ru.nto.guestmanagement.mobile.data.RequestsApi
import ru.nto.guestmanagement.mobile.di.AppContainer
import ru.nto.guestmanagement.mobile.ui.refresh.RefreshGate
import java.io.IOException

class RequestDetailsViewModel(
    container: AppContainer,
    private val requestId: Long,
) : ViewModel() {

    private val api = RequestsApi(container.httpClient)
    private val session = container.session
    private val refreshGate = RefreshGate()

    var state by mutableStateOf(RequestDetailsState())
        private set

    fun refresh() {
        if (state.isCancelling || state.sessionExpired) {
            return
        }

        refreshGate.launch(viewModelScope) {
            state = state.copy(isRefreshing = true)

            try {
                val code = session.current()

                loadDetails(code)
            } catch (_: IOException) {
                currentCoroutineContext().ensureActive()

                state = state.copy(hasLoadError = true)
            } finally {
                if (currentCoroutineContext().isActive) {
                    state = state.copy(isRefreshing = false)
                }
            }
        }
    }

    fun showCancelDialog() {
        if (state.canCancel && !state.sessionExpired) {
            state = state.copy(showCancelDialog = true)
        }
    }

    fun dismissCancelDialog() {
        state = state.copy(showCancelDialog = false)
    }

    fun confirmCancel() {
        if (!state.showCancelDialog || !state.canCancel || state.sessionExpired) {
            return
        }

        refreshGate.cancel()

        state = state.copy(
            isRefreshing = false,
            isCancelling = true,
            showCancelDialog = false,
        )

        viewModelScope.launch {
            try {
                val code = session.current()

                val result = if (code == null) {
                    ApiResult.Unauthorized
                } else {
                    api.cancel(code, requestId)
                }

                ensureActive()

                when (result) {
                    is ApiResult.Success -> {
                        state = state.copy(
                            details = result.value,
                            cancelError = null,
                            hasLoadError = false,
                        )
                    }

                    ApiResult.Unauthorized -> {
                        expireSession()
                    }

                    is ApiResult.Conflict -> {
                        state = state.copy(cancelError = R.string.details_cancel_conflict)

                        loadDetails(code)
                    }

                    ApiResult.Network, is ApiResult.Failure -> {
                        state = state.copy(cancelError = R.string.details_cancel_network)
                    }

                    else -> {
                        state = state.copy(cancelError = R.string.details_cancel_other)
                    }
                }
            } catch (_: IOException) {
                state = state.copy(cancelError = R.string.details_cancel_network)
            } finally {
                state = state.copy(isCancelling = false)
            }
        }
    }

    private suspend fun loadDetails(code: String?) {
        val result = if (code == null) {
            ApiResult.Unauthorized
        } else {
            api.get(code, requestId)
        }

        currentCoroutineContext().ensureActive()

        when (result) {
            is ApiResult.Success -> {
                val details = result.value
                val stillPending = details.status == RequestStatus.PENDING

                state = state.copy(
                    details = details,
                    hasLoadError = false,
                    showCancelDialog = state.showCancelDialog && stillPending,
                )
            }

            ApiResult.Unauthorized -> {
                expireSession()
            }

            else -> {
                state = state.copy(hasLoadError = true)
            }
        }
    }

    private suspend fun expireSession() {
        dismissCancelDialog()

        session.clear()
        currentCoroutineContext().ensureActive()

        state = state.copy(sessionExpired = true)
    }
}