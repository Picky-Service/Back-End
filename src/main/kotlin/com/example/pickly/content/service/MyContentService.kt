package com.example.pickly.content.service

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.common.response.PageResponse
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.dto.CreateStatusResponse
import com.example.pickly.content.dto.ItemStatResponse
import com.example.pickly.content.dto.MyContentResponse
import com.example.pickly.content.dto.MyContentSetResponse
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.content.repository.SetStatsRepository
import com.example.pickly.infrastructure.redis.RedisService
import com.example.pickly.user.repository.UserRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID

@Service
class MyContentService(
    private val contentSetRepository: ContentSetRepository,
    private val setStatsRepository: SetStatsRepository,
    private val userRepository: UserRepository,
    private val redisService: RedisService,
) {

    companion object {
        private const val DAILY_CREATE_LIMIT = 1
    }

    @Transactional(readOnly = true)
    fun getMyContent(
        userId: UUID,
        status: ContentStatus?,
        page: Int,
        size: Int,
    ): MyContentResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { BusinessException(ErrorCode.USER_NOT_FOUND) }

        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))

        val pageResult = if (status != null) {
            contentSetRepository.findByCreatedByAndStatus(userId, status, pageable)
        } else {
            contentSetRepository.findByCreatedBy(userId, pageable)
        }

        val sets = pageResult.map { contentSet ->
            val setId = contentSet.setId!!
            val stats = setStatsRepository.findBySetIdWithItem(setId)

            val completionCount = stats.maxOfOrNull { it.completionCount }
                ?: redisService.getCompletion(setId)
            val controversyScore = if (stats.isNotEmpty()) {
                stats.map { it.controversyScore }.average()
            } else {
                0.0
            }
            val itemStats = stats.map { ss ->
                val winRate = if (ss.totalMatchups > 0) {
                    ss.winCount.toDouble() / ss.totalMatchups
                } else {
                    0.0
                }
                ItemStatResponse(
                    itemId = ss.item.itemId!!,
                    text = ss.item.text,
                    imageUrl = ss.item.imageUrl,
                    winCount = ss.winCount,
                    totalMatchups = ss.totalMatchups,
                    winRate = winRate,
                )
            }.sortedByDescending { it.winRate }

            MyContentSetResponse(
                setId = setId,
                title = contentSet.title,
                type = contentSet.type,
                status = contentSet.status,
                participants = redisService.getParticipants(setId),
                shareCount = redisService.getShareCount(setId),
                completionCount = completionCount,
                controversyScore = controversyScore,
                itemStats = itemStats,
                createdAt = contentSet.createdAt,
            )
        }

        val createStatus = computeCreateStatus(user.dailyCreateCount, user.lastCreateDate)

        return MyContentResponse(
            createStatus = createStatus,
            sets = PageResponse.from(sets),
        )
    }

    private fun computeCreateStatus(dailyCreateCount: Int, lastCreateDate: LocalDate?): CreateStatusResponse {
        val todayUtc = LocalDate.now(ZoneOffset.UTC)
        val tomorrowMidnightUtc = todayUtc.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC)

        val canCreate = if (lastCreateDate == todayUtc) {
            dailyCreateCount < DAILY_CREATE_LIMIT
        } else {
            // Different day or never created => can create
            true
        }

        return CreateStatusResponse(
            canCreateToday = canCreate,
            nextResetAt = tomorrowMidnightUtc,
        )
    }
}
