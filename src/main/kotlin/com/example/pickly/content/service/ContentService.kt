package com.example.pickly.content.service

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.domain.Item
import com.example.pickly.content.dto.ContentSetResponse
import com.example.pickly.content.dto.CreateContentSetRequest
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.infrastructure.event.EventLoggingService
import com.example.pickly.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID

@Service
class ContentService(
    private val contentSetRepository: ContentSetRepository,
    private val userRepository: UserRepository,
    private val contentFilterService: ContentFilterService,
    private val imageFilterService: ImageFilterService,
    private val eventLoggingService: EventLoggingService,
) {

    @Transactional
    fun createContentSet(userId: UUID, request: CreateContentSetRequest): ContentSetResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { BusinessException(ErrorCode.USER_NOT_FOUND) }

        val todayUtc = LocalDate.now(ZoneOffset.UTC)
        if (user.lastCreateDate == todayUtc && user.dailyCreateCount >= 1) {
            throw BusinessException(ErrorCode.DAILY_LIMIT_EXCEEDED)
        }

        validateItemCount(request.type, request.items.size)

        // 금칙어 필터: title + 모든 item.text
        val allTexts = listOf(request.title) + request.items.map { it.text }
        contentFilterService.validate(*allTexts.toTypedArray())

        // 이미지 URL 검증: HTTPS, 확장자, 차단 도메인
        imageFilterService.validate(request.items.map { it.imageUrl })

        val contentSet = ContentSet(
            type = request.type,
            title = request.title,
            category = request.category,
            spiceLevel = request.spiceLevel,
            language = request.language,
            status = ContentStatus.PENDING,
            createdBy = userId,
        )

        request.items.forEachIndexed { index, itemRequest ->
            contentSet.items.add(
                Item(
                    contentSet = contentSet,
                    text = itemRequest.text,
                    imageUrl = itemRequest.imageUrl,
                    position = index,
                ),
            )
        }

        contentSetRepository.save(contentSet)

        // GA4 이벤트 로깅
        eventLoggingService.logUgcCreate(userId, contentSet.setId!!, request.type.name, request.category)

        if (user.lastCreateDate == todayUtc) {
            user.dailyCreateCount += 1
        } else {
            user.dailyCreateCount = 1
            user.lastCreateDate = todayUtc
        }

        return ContentSetResponse.from(contentSet)
    }

    @Transactional(readOnly = true)
    fun getContentSet(setId: UUID, userId: UUID?): ContentSetResponse {
        val contentSet = contentSetRepository.findByIdWithItems(setId)
            ?: throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)

        // APPROVED는 누구나 조회 가능, 자신의 콘텐츠는 모든 상태 조회 가능
        if (contentSet.status != ContentStatus.APPROVED && contentSet.createdBy != userId) {
            throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)
        }

        return ContentSetResponse.from(contentSet)
    }

    @Transactional
    fun deleteContentSet(setId: UUID, userId: UUID) {
        val contentSet = contentSetRepository.findById(setId)
            .orElseThrow { BusinessException(ErrorCode.CONTENT_NOT_FOUND) }

        if (contentSet.createdBy != userId) {
            throw BusinessException(ErrorCode.FORBIDDEN)
        }

        contentSetRepository.delete(contentSet)
    }

    private fun validateItemCount(type: ContentType, count: Int) {
        val valid = when (type) {
            ContentType.WORLDCUP -> count == 16
            ContentType.BALANCE -> count == 2
            ContentType.RANKING -> count in 5..10
        }
        if (!valid) {
            throw BusinessException(ErrorCode.INVALID_ITEM_COUNT)
        }
    }
}
