package ru.nto.guestmanagement.mobile.ui.list

import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.data.RequestStatus
import ru.nto.guestmanagement.mobile.data.RequestSummary

internal enum class RequestFilter(
    val status: RequestStatus?,
    val label: Int,
    val tag: String,
) {
    ALL(null, R.string.filter_all, "requests_filter_all"),
    PENDING(RequestStatus.PENDING, R.string.filter_pending, "requests_filter_pending"),
    APPROVED(RequestStatus.APPROVED, R.string.filter_approved, "requests_filter_approved"),
    REJECTED(RequestStatus.REJECTED, R.string.filter_rejected, "requests_filter_rejected"),
    CANCELLED(RequestStatus.CANCELLED, R.string.filter_cancelled, "requests_filter_cancelled"),
}

internal enum class ListNotice {
    LOAD_ERROR, OFFLINE, SESSION_CLEAR_ERROR
}

internal enum class ListSession {
    ACTIVE, CLEARING, LOGGED_OUT, EXPIRED
}

internal data class RequestListState(
    val filter: RequestFilter = RequestFilter.ALL,
    val requests: List<RequestSummary>? = null,
    val isRefreshing: Boolean = false,
    val notice: ListNotice? = null,
    val session: ListSession = ListSession.ACTIVE,
)
