package com.jarvis.assistant.data

enum class ErrorKind { NOT_CONFIGURED, NETWORK, TIMEOUT, UNAUTHORIZED, BUSY, RATE_LIMITED, BAD_REQUEST, SERVER, BAD_RESPONSE }

class ApiException(
    val kind: ErrorKind,
    val userMessage: String,
    val retryAfterSec: Int? = null,
) : Exception(userMessage) {
    /** Kullanıcıya "Tekrar dene" düğmesi gösterilmeli mi. */
    val retryable: Boolean get() = kind in setOf(ErrorKind.NETWORK, ErrorKind.TIMEOUT, ErrorKind.BUSY, ErrorKind.RATE_LIMITED, ErrorKind.SERVER)
}
