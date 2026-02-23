package com.example.pickly.ranking.service

import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.content.repository.SetScoreProjection
import com.example.pickly.content.repository.SetStatsRepository
import com.example.pickly.infrastructure.redis.RedisService
import com.example.pickly.ranking.dto.RankingItemResponse
import com.example.pickly.ranking.dto.RankingResponse
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.ObjectMapper
import java.time.LocalDateTime

@Service
class RankingService(
    private val contentSetRepository: ContentSetRepository,
    private val setStatsRepository: SetStatsRepository,
    private val redisService: RedisService,
    private val objectMapper: ObjectMapper,
) {

    @Transactional(readOnly = true)
    fun getRankings(
        period: String,
        sort: String,
        category: String?,
        type: ContentType?,
        page: Int,
        size: Int,
    ): RankingResponse {
        val cacheKey = "$period:$sort:${category ?: "all"}:${type ?: "all"}:$page:$size"

        // Try cache first
        val cached = redisService.getRankingCache(cacheKey)
        if (cached != null) {
            return objectMapper.readValue(cached, RankingResponse::class.java)
        }

        val since = resolvePeriodSince(period)
        val pageable = PageRequest.of(page, size)

        // Try scored path first
        val scoredIds = resolveSetIdsBySortParam(sort, since, category, type, pageable)

        val rankedItems: List<RankingItemResponse>
        val totalPages: Int

        if (scoredIds.isNotEmpty()) {
            val scoredSets = contentSetRepository.findAllBySetIdInWithItems(scoredIds)
            val setIdOrder = scoredIds.withIndex().associate { (index, id) -> id to index }
            val orderedSets = scoredSets.sortedBy { setIdOrder[it.setId] ?: Int.MAX_VALUE }

            val statsMap = setStatsRepository.findSetScoresBySetIds(scoredIds)
                .associateBy { it.getSetId() }

            rankedItems = orderedSets.mapIndexed { index, cs ->
                toRankingItemFromStats(cs, statsMap[cs.setId], page * size + index + 1, sort)
            }
            // 정확한 totalPages: count 쿼리 사용
            val totalCount = setStatsRepository.countDistinctSets(
                ContentStatus.APPROVED, since, category, type,
            )
            totalPages = ((totalCount + size - 1) / size).toInt()
        } else {
            // Fallback to existing query
            val pageResult = contentSetRepository.findForRanking(
                status = ContentStatus.APPROVED,
                since = since,
                category = category,
                type = type,
                pageable = pageable,
            )
            rankedItems = pageResult.content.mapIndexed { index, contentSet ->
                toRankingItem(contentSet, page * size + index + 1)
            }
            totalPages = pageResult.totalPages
        }

        val response = RankingResponse(
            period = period,
            sortBy = sort,
            items = rankedItems,
            page = page,
            totalPages = totalPages,
        )

        // Cache the result (non-critical)
        try {
            redisService.setRankingCache(cacheKey, objectMapper.writeValueAsString(response))
        } catch (_: Exception) {
            // Cache failure is non-critical
        }

        return response
    }

    private fun resolveSetIdsBySortParam(
        sort: String,
        since: LocalDateTime?,
        category: String?,
        type: ContentType?,
        pageable: Pageable,
    ): List<java.util.UUID> {
        return when (sort) {
            "popular" -> setStatsRepository.findSetIdsByPopularity(
                ContentStatus.APPROVED, since, category, type, pageable,
            )
            "controversial" -> setStatsRepository.findSetIdsByControversy(
                ContentStatus.APPROVED, since, category, type, pageable,
            )
            "trending" -> setStatsRepository.findSetIdsTrending(
                ContentStatus.APPROVED,
                since ?: LocalDateTime.now().minusHours(24),
                category, type, pageable,
            )
            "completion" -> setStatsRepository.findSetIdsByCompletion(
                ContentStatus.APPROVED, since, category, type, pageable,
            )
            else -> setStatsRepository.findSetIdsByPopularity(
                ContentStatus.APPROVED, since, category, type, pageable,
            )
        }
    }

    private fun toRankingItemFromStats(
        contentSet: ContentSet,
        stats: SetScoreProjection?,
        rank: Int,
        sort: String,
    ): RankingItemResponse {
        val participants = stats?.getTotalMatchups()
            ?: redisService.getParticipants(contentSet.setId!!)
        val controversyScore = stats?.getAvgControversy() ?: 0.0
        val completionCount = stats?.getCompletionCount() ?: 0L

        val score = when (sort) {
            "popular" -> participants.toDouble()
            "controversial" -> controversyScore * 100.0
            "trending" -> participants.toDouble()
            "completion" -> completionCount.toDouble()
            else -> participants.toDouble()
        }

        val thumbnailUrl = contentSet.items
            .sortedBy { it.position }
            .firstOrNull()
            ?.imageUrl

        return RankingItemResponse(
            rank = rank,
            setId = contentSet.setId!!,
            title = contentSet.title,
            type = contentSet.type,
            score = score,
            participants = participants,
            controversyScore = controversyScore,
            thumbnailUrl = thumbnailUrl,
        )
    }

    private fun resolvePeriodSince(period: String): LocalDateTime? {
        return when (period) {
            "24h" -> LocalDateTime.now().minusHours(24)
            "7d" -> LocalDateTime.now().minusDays(7)
            "all" -> null
            else -> null
        }
    }

    /** 폴백용: SetStats 없을 때 기존 방식 */
    private fun toRankingItem(contentSet: ContentSet, rank: Int): RankingItemResponse {
        val setId = contentSet.setId!!
        val participants = redisService.getParticipants(setId)
        val score = participants.toDouble()
        val controversyScore = 0.0

        val thumbnailUrl = contentSet.items
            .sortedBy { it.position }
            .firstOrNull()
            ?.imageUrl

        return RankingItemResponse(
            rank = rank,
            setId = setId,
            title = contentSet.title,
            type = contentSet.type,
            score = score,
            participants = participants,
            controversyScore = controversyScore,
            thumbnailUrl = thumbnailUrl,
        )
    }
}
