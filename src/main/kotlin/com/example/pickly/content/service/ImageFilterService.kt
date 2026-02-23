package com.example.pickly.content.service

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import org.springframework.stereotype.Service
import java.net.URI

/**
 * 이미지 URL 검증 필터 (Phase 1 MVP).
 *
 * Phase 1: URL 형식 + HTTPS + 허용 확장자 + 차단 도메인 검사.
 * Phase 2: 실제 이미지 다운로드 + ML 기반 NSFW 분류 추가 예정.
 */
@Service
class ImageFilterService {

    companion object {
        private val ALLOWED_EXTENSIONS = setOf("jpg", "jpeg", "png", "gif", "webp", "svg")

        private val BLOCKED_DOMAINS = setOf(
            "pornhub.com", "xvideos.com", "xnxx.com", "xhamster.com",
            "redtube.com", "youporn.com", "tube8.com", "spankbang.com",
            "rule34.xxx", "e-hentai.org", "nhentai.net", "gelbooru.com",
        )

        private const val MAX_URL_LENGTH = 500
    }

    fun validate(imageUrls: List<String?>) {
        imageUrls.filterNotNull().filter { it.isNotBlank() }.forEach { url ->
            validateSingle(url)
        }
    }

    private fun validateSingle(url: String) {
        if (url.length > MAX_URL_LENGTH) {
            throw BusinessException(ErrorCode.INVALID_IMAGE_URL)
        }

        val uri = try {
            URI.create(url)
        } catch (_: Exception) {
            throw BusinessException(ErrorCode.INVALID_IMAGE_URL)
        }

        // HTTPS 필수
        if (uri.scheme != "https") {
            throw BusinessException(ErrorCode.INVALID_IMAGE_URL)
        }

        val host = uri.host?.lowercase()
        if (host.isNullOrBlank()) {
            throw BusinessException(ErrorCode.INVALID_IMAGE_URL)
        }

        // 차단 도메인
        if (BLOCKED_DOMAINS.any { host == it || host.endsWith(".$it") }) {
            throw BusinessException(ErrorCode.CONTENT_REJECTED)
        }

        // 허용 확장자 (쿼리스트링 제거 후 체크, CDN URL은 확장자 없을 수 있으므로 있을 때만 검증)
        val path = uri.path?.lowercase() ?: return
        val lastSegment = path.substringAfterLast('/')
        if (lastSegment.contains('.')) {
            val ext = lastSegment.substringAfterLast('.')
            if (ext !in ALLOWED_EXTENSIONS) {
                throw BusinessException(ErrorCode.INVALID_IMAGE_URL)
            }
        }
    }
}
