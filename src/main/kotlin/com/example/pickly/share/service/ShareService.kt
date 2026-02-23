package com.example.pickly.share.service

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.common.service.MessageService
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.infrastructure.event.EventLoggingService
import com.example.pickly.infrastructure.redis.RedisService
import com.example.pickly.share.domain.ShareLog
import com.example.pickly.share.dto.OgMetaResponse
import com.example.pickly.share.dto.ShareCardResponse
import com.example.pickly.share.dto.ReferralTrackRequest
import com.example.pickly.share.dto.ReferralTrackResponse
import com.example.pickly.share.dto.ShareSetSummary
import com.example.pickly.share.repository.ShareLogRepository
import com.example.pickly.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class ShareService(
    private val shareLogRepository: ShareLogRepository,
    private val contentSetRepository: ContentSetRepository,
    private val userRepository: UserRepository,
    private val redisService: RedisService,
    private val eventLoggingService: EventLoggingService,
    private val messageService: MessageService,
) {

    companion object {
        private const val SHARE_CODE_LENGTH = 8
        private val SHARE_CODE_CHARS = ('A'..'Z') + ('a'..'z') + ('0'..'9')
    }

    @Transactional
    fun getShareCard(setId: UUID, userId: UUID?): ShareCardResponse {
        val contentSet = contentSetRepository.findByIdWithItems(setId)
            ?: throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)

        if (contentSet.status != ContentStatus.APPROVED) {
            throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)
        }

        val user = userId?.let {
            userRepository.findById(it).orElse(null)
        }

        val shareCode = generateShareCode()

        val shareLog = ShareLog(
            user = user,
            contentSet = contentSet,
            shareCode = shareCode,
        )
        shareLogRepository.save(shareLog)

        // Redis INCR for real-time share count
        redisService.incrementShareCount(contentSet.setId!!)

        // GA4 이벤트 로깅
        eventLoggingService.logShare(userId, contentSet.setId!!, shareCode)

        val deepLink = "/t/${contentSet.setId}?ref=$shareCode"

        val ogMeta = OgMetaResponse(
            title = contentSet.title,
            description = buildOgDescription(contentSet.type.name, contentSet.category),
            imageUrl = "/api/v1/share/${contentSet.setId}/og-image",
        )

        val setSummary = ShareSetSummary(
            setId = contentSet.setId!!,
            type = contentSet.type,
            title = contentSet.title,
            category = contentSet.category,
        )

        return ShareCardResponse(
            shareCode = shareCode,
            deepLink = deepLink,
            ogMeta = ogMeta,
            setSummary = setSummary,
        )
    }

    @Transactional
    fun trackReferral(request: ReferralTrackRequest, userId: UUID?): ReferralTrackResponse {
        val shareCode = request.ref.trim()

        if (shareCode.isBlank()) {
            throw BusinessException(ErrorCode.INVALID_INPUT)
        }

        val shareLog = shareLogRepository.findByShareCode(shareCode)
            ?: throw BusinessException(ErrorCode.RESOURCE_NOT_FOUND)

        request.channel
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.let { shareLog.channel = it }

        eventLoggingService.logReferral(userId, shareLog.contentSet.setId!!, shareCode, shareLog.channel)

        return ReferralTrackResponse(
            setId = shareLog.contentSet.setId!!,
            contentType = shareLog.contentSet.type,
            shareCode = shareCode,
            channel = shareLog.channel,
        )
    }

    private fun generateShareCode(): String {
        // Retry loop handles the extremely unlikely case of a collision on the unique constraint
        repeat(5) {
            val code = (1..SHARE_CODE_LENGTH)
                .map { SHARE_CODE_CHARS.random() }
                .joinToString("")
            if (shareLogRepository.findByShareCode(code) == null) {
                return code
            }
        }
        // Fallback: UUID-based code guarantees uniqueness
        return UUID.randomUUID().toString().replace("-", "").take(SHARE_CODE_LENGTH)
    }

    private fun buildOgDescription(typeName: String, category: String): String {
        val key = when (typeName) {
            "WORLDCUP", "BALANCE", "RANKING" -> "og.description.$typeName"
            else -> "og.description.DEFAULT"
        }
        return messageService.get(key, category)
    }
}
