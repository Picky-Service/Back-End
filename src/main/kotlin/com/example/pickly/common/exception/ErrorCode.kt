package com.example.pickly.common.exception

import org.springframework.http.HttpStatus

enum class ErrorCode(
    val status: HttpStatus,
    val code: String,
    val message: String,
) {
    // 400 Bad Request
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "COMMON_001", "잘못된 입력값입니다"),
    INVALID_ITEM_COUNT(HttpStatus.BAD_REQUEST, "CONTENT_001", "아이템 수가 올바르지 않습니다"),
    CONTENT_REJECTED(HttpStatus.BAD_REQUEST, "CONTENT_002", "콘텐츠가 정책에 의해 거부되었습니다"),
    INVALID_IMAGE_URL(HttpStatus.BAD_REQUEST, "CONTENT_005", "유효하지 않은 이미지 URL입니다"),
    INVALID_TOKEN(HttpStatus.BAD_REQUEST, "AUTH_001", "유효하지 않은 토큰입니다"),

    // 401 Unauthorized
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "AUTH_002", "인증이 필요합니다"),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "AUTH_003", "토큰이 만료되었습니다"),

    // 403 Forbidden
    FORBIDDEN(HttpStatus.FORBIDDEN, "AUTH_004", "접근 권한이 없습니다"),
    ACCOUNT_BANNED(HttpStatus.FORBIDDEN, "AUTH_005", "정지된 계정입니다"),

    // 404 Not Found
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "USER_001", "사용자를 찾을 수 없습니다"),
    CONTENT_NOT_FOUND(HttpStatus.NOT_FOUND, "CONTENT_003", "콘텐츠를 찾을 수 없습니다"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "COMMON_002", "리소스를 찾을 수 없습니다"),

    // 409 Conflict
    DUPLICATE_RESOURCE(HttpStatus.CONFLICT, "COMMON_003", "이미 존재하는 리소스입니다"),
    ALREADY_VOTED(HttpStatus.CONFLICT, "VOTE_001", "이미 투표한 콘텐츠입니다"),

    // 429 Too Many Requests
    DAILY_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "CONTENT_004", "일일 생성 한도를 초과했습니다"),
    AD_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "AD_001", "일일 광고 노출 한도를 초과했습니다"),

    // 404 (추가)
    REPORT_NOT_FOUND(HttpStatus.NOT_FOUND, "REPORT_001", "신고를 찾을 수 없습니다"),

    // 400 (추가)
    INVALID_ACTION(HttpStatus.BAD_REQUEST, "COMMON_004", "유효하지 않은 액션입니다"),

    // 500 Internal Server Error
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "COMMON_999", "서버 내부 오류가 발생했습니다"),
}
