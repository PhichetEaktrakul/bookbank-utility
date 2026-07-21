package com.gcap.center.model

data class ApiResponse<out T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null
) {
    companion object {
        fun <T> ok(data: T, message: String? = null) = ApiResponse(success = true, message = message, data = data)
        fun message(message: String) = ApiResponse<Nothing>(success = true, message = message)
        fun error(message: String) = ApiResponse<Nothing>(success = false, message = message)
    }
}
