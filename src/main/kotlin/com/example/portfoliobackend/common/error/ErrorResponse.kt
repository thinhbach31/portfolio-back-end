package com.example.portfoliobackend.common.error

import java.time.LocalDateTime

data class ErrorResponse(
    val status: Int,
    val error: String,
    val message: String,
    val fieldErrors: List<FieldError>?,
    val timestamp: LocalDateTime
) {
    data class FieldError(val field: String, val message: String)
}
