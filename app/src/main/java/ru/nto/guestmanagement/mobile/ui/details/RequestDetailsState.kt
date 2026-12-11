package ru.nto.guestmanagement.mobile.ui.details

import ru.nto.guestmanagement.mobile.data.RequestDetails
import ru.nto.guestmanagement.mobile.data.RequestStatus

data class RequestDetailsState(
    val details: RequestDetails? = null,
    val isRefreshing: Boolean = false,
    val isCancelling: Boolean = false,
    val hasLoadError: Boolean = false,
    val cancelError: Int? = null,
    val showCancelDialog: Boolean = false,
    val sessionExpired: Boolean = false,
) {
    val canCancel: Boolean
        get() = details?.status == RequestStatus.PENDING && !isCancelling
}