package com.example.pickly.common.response

import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant

@Schema(description = "공통 API 응답 래퍼")
data class ApiResponse<T>(
    @Schema(description = "성공 여부", example = "true")
    val success: Boolean,

    @Schema(description = "응답 데이터")
    val data: T? = null,

    @Schema(description = "에러 코드", example = "DUPLICATE_REPORT")
    val code: String? = null,

    @Schema(description = "에러 메시지", example = "이미 신고한 콘텐츠입니다")
    val message: String? = null,

    @Schema(description = "응답 시간", example = "2026-01-15T10:30:00Z")
    val timestamp: Instant = Instant.now(),
) {
    companion object {
        fun <T> success(data: T): ApiResponse<T> =
            ApiResponse(success = true, data = data)

        fun error(code: String, message: String): ApiResponse<Nothing> =
            ApiResponse(success = false, code = code, message = message)
    }
}
