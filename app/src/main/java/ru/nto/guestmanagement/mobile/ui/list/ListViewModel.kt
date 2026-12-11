package ru.nto.guestmanagement.mobile.ui.list

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.ApiResult
import ru.nto.guestmanagement.mobile.data.RequestsApi
import ru.nto.guestmanagement.mobile.di.AppContainer
import ru.nto.guestmanagement.mobile.ui.refresh.RefreshGate
import java.io.IOException

internal class ListViewModel(container: AppContainer) : ViewModel() {

    private val api = RequestsApi(container.httpClient)
    private val session = container.session
    private val refreshGate = RefreshGate()

    var state by mutableStateOf(RequestListState())
        private set

    fun selectFilter(filter: RequestFilter) {
        if (state.session != ListSession.ACTIVE || state.filter == filter) {
            return
        }

        refreshGate.cancel()
        state = RequestListState(filter = filter)

        refresh()
    }

    fun refresh() {
        if (state.session != ListSession.ACTIVE) {
            return
        }

        val status = state.filter.status

        refreshGate.launch(viewModelScope) {
            val notice = if (state.notice == ListNotice.OFFLINE) {
                ListNotice.OFFLINE
            } else {
                null
            }

            state = state.copy(isRefreshing = true, notice = notice)

            val result = try {
                val code = session.current()

                if (code.isNullOrBlank()) {
                    ApiResult.Unauthorized
                } else {
                    api.list(code, status)
                }
            } catch (_: IOException) {
                ApiResult.Network
            }

            currentCoroutineContext().ensureActive()

            when (result) {
                is ApiResult.Success -> {
                    state = state.copy(
                        requests = result.value,
                        isRefreshing = false,
                        notice = null,
                    )
                }

                ApiResult.Unauthorized -> {
                    clearSessionAndLeave(ListSession.EXPIRED)
                }

                else -> {
                    val error = if (state.requests == null) {
                        ListNotice.LOAD_ERROR
                    } else {
                        ListNotice.OFFLINE
                    }

                    state = state.copy(isRefreshing = false, notice = error)
                }
            }
        }
    }

    fun leaveList(): Boolean {
        if (state.session != ListSession.ACTIVE) {
            return false
        }

        refreshGate.cancel()
        state = state.copy(isRefreshing = false)

        return true
    }

    fun logout() {
        if (leaveList()) {
            clearSessionAndLeave(ListSession.LOGGED_OUT)
        }
    }

    private fun clearSessionAndLeave(destination: ListSession) {
        state = state.copy(session = ListSession.CLEARING, isRefreshing = false)

        viewModelScope.launch {
            try {
                session.clear()

                state = state.copy(session = destination)
            } catch (_: IOException) {
                state = state.copy(
                    session = ListSession.ACTIVE,
                    notice = ListNotice.SESSION_CLEAR_ERROR,
                )
            }
        }
    }
}
