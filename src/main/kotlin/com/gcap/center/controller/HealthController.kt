package com.gcap.center.controller

import com.gcap.center.model.ApiResponse
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/gcenter/api")
class HealthController {

    // ================= ดูสถานะ API =================
    @GetMapping("/health")
    fun health(): ResponseEntity<ApiResponse<Map<String, String>>> {
        return ResponseEntity.ok(
            ApiResponse.ok(
                mapOf(
                    "service" to "Center API",
                    "status" to "UP",
                    "timestamp" to LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                )
            )
        )
    }

    @GetMapping("/version")
    fun version(): ResponseEntity<ApiResponse<Map<String, String>>> {
        return ResponseEntity.ok(
            ApiResponse.ok(
                mapOf(
                    "version" to "1.0.0",
                    "build" to "2026-07-17"
                )
            )
        )
    }
}
