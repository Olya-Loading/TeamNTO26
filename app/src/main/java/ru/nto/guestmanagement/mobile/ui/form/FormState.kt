package ru.nto.guestmanagement.mobile.ui.form

import ru.nto.guestmanagement.mobile.R

internal enum class FormField(
    val label: Int,
    val inputTag: String,
    val errorTag: String,
    val serverKey: String?
) {
    FULL_NAME(R.string.form_full_name, "form_full_name", "form_error_fullName", "fullName"),
    PHONE(R.string.form_phone, "form_phone", "form_error_phone", "phone"),
    ORGANIZATION(
        R.string.form_organization,
        "form_organization",
        "form_error_organization",
        "organization"
    ),
    PURPOSE(R.string.form_purpose, "form_purpose", "form_error_purpose", "purpose"),
    DATE(R.string.form_date, "form_date", "form_error_date", null),
    TIME_FROM(R.string.form_time_from, "form_time_from", "form_error_validFrom", "validFrom"),
    TIME_TO(R.string.form_time_to, "form_time_to", "form_error_validTo", "validTo")
}

internal enum class FormDestination { CREATED, SESSION_EXPIRED }

internal data class FormState(
    val inputs: Map<FormField, String> = emptyMap(),
    val clientErrors: Map<FormField, Int> = emptyMap(),
    val serverErrors: Map<FormField, String> = emptyMap(),
    val commonError: Int? = null,
    val hasSubmitted: Boolean = false,
    val isLoading: Boolean = false,
    val destination: FormDestination? = null
) {
    fun input(field: FormField): String = inputs[field].orEmpty()
}
