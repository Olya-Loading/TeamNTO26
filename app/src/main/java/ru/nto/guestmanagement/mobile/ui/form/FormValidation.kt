package ru.nto.guestmanagement.mobile.ui.form

import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.data.CreateRequestBody
import ru.nto.guestmanagement.mobile.data.toApi
import ru.nto.guestmanagement.mobile.ui.form.FormField.DATE
import ru.nto.guestmanagement.mobile.ui.form.FormField.FULL_NAME
import ru.nto.guestmanagement.mobile.ui.form.FormField.ORGANIZATION
import ru.nto.guestmanagement.mobile.ui.form.FormField.PHONE
import ru.nto.guestmanagement.mobile.ui.form.FormField.PURPOSE
import ru.nto.guestmanagement.mobile.ui.form.FormField.TIME_FROM
import ru.nto.guestmanagement.mobile.ui.form.FormField.TIME_TO
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle
import java.util.Locale

private val DATE_PATTERN = Regex("[0-9]{2}\\.[0-9]{2}\\.[0-9]{4}")
private val TIME_PATTERN = Regex("[0-9]{2}:[0-9]{2}")
private val PHONE_PATTERN = Regex("\\+7[0-9]{10}")
private val DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.uuuu", Locale.ROOT)
    .withResolverStyle(ResolverStyle.STRICT)
private val TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
    .withResolverStyle(ResolverStyle.STRICT)

internal data class FormValidation(
    val errors: Map<FormField, Int>,
    val body: CreateRequestBody? = null
)

internal fun validateForm(state: FormState, now: LocalDateTime): FormValidation {
    val fullName = state.input(FULL_NAME).trim()
    val phone = state.input(PHONE).trim()
    val organization = state.input(ORGANIZATION).trim()
    val purpose = state.input(PURPOSE).trim()
    val date = parseDate(state.input(DATE))
    val from = parseTime(state.input(TIME_FROM))
    val to = parseTime(state.input(TIME_TO))

    val errors = mutableMapOf<FormField, Int>()
    if (fullName.length !in 5..150) errors[FULL_NAME] = R.string.form_error_full_name
    if (!PHONE_PATTERN.matches(phone)) errors[PHONE] = R.string.form_error_phone
    if (organization.length > 150) errors[ORGANIZATION] = R.string.form_error_organization
    if (purpose.length !in 5..200) errors[PURPOSE] = R.string.form_error_purpose
    if (date == null) errors[DATE] = R.string.form_error_date
    if (from == null) {
        errors[TIME_FROM] = R.string.form_error_time_from_format
    } else if (date != null && LocalDateTime.of(date, from).isBefore(now)) {
        errors[TIME_FROM] = R.string.form_error_time_from_past
    }
    if (to == null) {
        errors[TIME_TO] = R.string.form_error_time_to_format
    } else if (from != null && !to.isAfter(from)) {
        errors[TIME_TO] = R.string.form_error_time_to_order
    }
    if (date == null || from == null || to == null || errors.isNotEmpty()) {
        return FormValidation(errors)
    }

    val body = CreateRequestBody(
        fullName = fullName,
        phone = phone,
        organization = organization.ifEmpty { null },
        purpose = purpose,
        validFrom = LocalDateTime.of(date, from).toApi(),
        validTo = LocalDateTime.of(date, to).toApi()
    )
    return FormValidation(errors, body)
}

private fun parseDate(text: String): LocalDate? {
    if (!DATE_PATTERN.matches(text)) return null
    return try {
        LocalDate.parse(text, DATE_FORMAT).takeIf { it.year > 0 }
    } catch (_: DateTimeParseException) {
        null
    }
}

private fun parseTime(text: String): LocalTime? {
    if (!TIME_PATTERN.matches(text)) return null
    return try {
        LocalTime.parse(text, TIME_FORMAT)
    } catch (_: DateTimeParseException) {
        null
    }
}