package com.uzuu.letplay.domain.usecase.base

import com.uzuu.letplay.shared.error.AppException
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
private val SIX_DIGIT_CODE_REGEX = Regex("^\\d{6}$")
private const val MAX_EMAIL_LENGTH = 254
private const val MIN_LATITUDE = -90.0
private const val MAX_LATITUDE = 90.0
private const val MIN_LONGITUDE = -180.0
private const val MAX_LONGITUDE = 180.0

internal fun requireCondition(condition: Boolean, field: String, code: String, message: String) {
    if (!condition) {
        throw AppException.ValidationError(field = field, code = code, message = message)
    }
}

internal fun requireNonBlank(
    value: String?,
    field: String,
    code: String = "REQUIRED",
    message: String = "$field must not be blank"
): String {
    val trimmed = value?.trim().orEmpty()
    requireCondition(trimmed.isNotEmpty(), field = field, code = code, message = message)
    return trimmed
}

internal fun requireMaxLength(
    value: String,
    max: Int,
    field: String,
    code: String = "TOO_LONG",
    message: String = "$field must be at most $max characters"
): String {
    requireCondition(value.length <= max, field = field, code = code, message = message)
    return value
}

internal fun requireLengthRange(
    value: String,
    min: Int,
    max: Int,
    field: String,
    code: String = "INVALID_LENGTH",
    message: String = "$field must be between $min and $max characters"
): String {
    requireCondition(value.length in min..max, field = field, code = code, message = message)
    return value
}

internal fun requireOptionalTrimmedMax(value: String?, max: Int, field: String): String? {
    val trimmed = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    return requireMaxLength(trimmed, max = max, field = field)
}

internal fun requireEmail(rawEmail: String, field: String = "email"): String {
    val email = requireNonBlank(rawEmail, field = field, code = "INVALID_EMAIL", message = "Email cannot be blank")
    requireMaxLength(email, max = MAX_EMAIL_LENGTH, field = field, code = "INVALID_EMAIL", message = "Email is too long")
    requireCondition(EMAIL_REGEX.matches(email), field = field, code = "INVALID_EMAIL", message = "Email format is invalid")
    return email
}

internal fun requireSixDigitCode(rawCode: String, field: String = "userCode"): String {
    val code = requireNonBlank(rawCode, field = field, code = "INVALID_USER_CODE", message = "User code cannot be blank")
    requireCondition(
        SIX_DIGIT_CODE_REGEX.matches(code),
        field = field,
        code = "INVALID_USER_CODE",
        message = "User code must be 6 digits"
    )
    return code
}

internal fun requireRange(
    value: Int,
    range: IntRange,
    field: String,
    code: String = "OUT_OF_RANGE",
    message: String = "$field must be between ${range.first} and ${range.last}"
) {
    requireCondition(value in range, field = field, code = code, message = message)
}

internal fun requireNonNegative(value: Long, field: String, code: String = "INVALID_AMOUNT") {
    requireCondition(value >= 0L, field = field, code = code, message = "$field must be non-negative")
}

internal fun requirePositive(value: Long, field: String, code: String = "INVALID_AMOUNT") {
    requireCondition(value > 0L, field = field, code = code, message = "$field must be positive")
}

internal fun requireLatitude(value: Double, field: String = "latitude") {
    requireCondition(
        !value.isNaN() && value in MIN_LATITUDE..MAX_LATITUDE,
        field = field,
        code = "INVALID_COORDINATE",
        message = "$field must be between -90.0 and 90.0"
    )
}

internal fun requireLongitude(value: Double, field: String = "longitude") {
    requireCondition(
        !value.isNaN() && value in MIN_LONGITUDE..MAX_LONGITUDE,
        field = field,
        code = "INVALID_COORDINATE",
        message = "$field must be between -180.0 and 180.0"
    )
}

internal fun parseIsoTimestampMillis(raw: String?): Long {
    if (raw.isNullOrBlank()) return Long.MIN_VALUE
    val trimmed = raw.trim()
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSS",
        "yyyy-MM-dd'T'HH:mm:ss"
    )
    for (pattern in patterns) {
        val formatter = SimpleDateFormat(pattern, Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val position = ParsePosition(0)
        val parsed = formatter.parse(trimmed, position)
        if (parsed != null && position.index == trimmed.length) {
            return parsed.time
        }
    }
    return Long.MIN_VALUE
}
