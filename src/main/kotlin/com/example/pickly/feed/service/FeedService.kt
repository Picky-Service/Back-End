package com.example.pickly.feed.service

import com.example.pickly.common.domain.SpiceLevel
import com.example.pickly.common.service.MessageService
import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.content.repository.SetStatsRepository
import com.example.pickly.feed.domain.FeedSectionType
import com.example.pickly.feed.dto.FeedItemResponse
import com.example.pickly.feed.dto.FeedResponse
import com.example.pickly.feed.dto.FeedSectionResponse
import com.example.pickly.infrastructure.redis.RedisService
import com.example.pickly.user.domain.User
import com.example.pickly.user.repository.UserRepository
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.ObjectMapper
import java.time.LocalDateTime
import java.util.UUID

@Service
class FeedService(
    private val contentSetRepository: ContentSetRepository,
    private val setStatsRepository: SetStatsRepository,
    private val userRepository: UserRepository,
    private val redisService: RedisService,
    private val objectMapper: ObjectMapper,
    private val messageService: MessageService,
) {

    companion object {
        private const val SECTION_LIMIT = 10
    }

    @Transactional(readOnly = true)
    fun getFeed(userId: UUID?): FeedResponse {
        val user = userId?.let { userRepository.findById(it).orElse(null) }
        val allowedLevels = computeAllowedSpiceLevels(user?.spiceLevel)
        val spiceFilter: (ContentSet) -> Boolean = if (allowedLevels != null) {
            { it.spiceLevel in allowedLevels }
        } else {
            { true }
        }
        val spiceTier = allowedLevels?.lastOrNull()?.name?.lowercase() ?: "all"

        val sections = listOf(
            buildTodaysWorldcup(spiceFilter, spiceTier),
            buildHotDebates(spiceFilter, spiceTier),
            buildTrending(spiceFilter, spiceTier),
            buildByCategory(user, spiceFilter, spiceTier),
        )
        return FeedResponse(sections = sections)
    }

    private fun computeAllowedSpiceLevels(spiceLevel: SpiceLevel?): List<SpiceLevel>? {
        return when (spiceLevel) {
            SpiceLevel.MILD -> listOf(SpiceLevel.MILD)
            SpiceLevel.MEDIUM -> listOf(SpiceLevel.MILD, SpiceLevel.MEDIUM)
            SpiceLevel.HOT, null -> null // no filter
        }
    }

    private fun buildTodaysWorldcup(
        spiceFilter: (ContentSet) -> Boolean,
        spiceTier: String,
    ): FeedSectionResponse {
        return buildCachedSection(FeedSectionType.TODAYS_WORLDCUP, spiceTier) {
            val since = LocalDateTime.now().minusHours(24)
            val scoredIds = setStatsRepository.findSetIdsTodaysWorldcup(
                ContentStatus.APPROVED, ContentType.WORLDCUP, since,
                PageRequest.of(0, SECTION_LIMIT),
            )
            val sets = fetchScoredSets(scoredIds, {
                contentSetRepository.findFeedByStatusAndTypeAfter(
                    ContentStatus.APPROVED, ContentType.WORLDCUP, since,
                )
            }, SECTION_LIMIT, spiceFilter)
            toFeedItemsWithStats(sets)
        }
    }

    private fun buildHotDebates(
        spiceFilter: (ContentSet) -> Boolean,
        spiceTier: String,
    ): FeedSectionResponse {
        return buildCachedSection(FeedSectionType.HOT_DEBATES, spiceTier) {
            val scoredIds = setStatsRepository.findSetIdsByControversy(
                ContentStatus.APPROVED, null, null, null,
                PageRequest.of(0, SECTION_LIMIT),
            )
            val sets = fetchScoredSets(scoredIds, {
                contentSetRepository.findFeedHotDebates(ContentStatus.APPROVED, ContentType.BALANCE)
            }, SECTION_LIMIT, spiceFilter)
            toFeedItemsWithStats(sets)
        }
    }

    private fun buildTrending(
        spiceFilter: (ContentSet) -> Boolean,
        spiceTier: String,
    ): FeedSectionResponse {
        return buildCachedSection(FeedSectionType.TRENDING, spiceTier) {
            // Phase 2: Redis 투표 velocity 기반 트렌딩
            val trendingIds = redisService.getTrendingSetIds(SECTION_LIMIT)

            if (trendingIds.isNotEmpty()) {
                val sets = contentSetRepository.findAllBySetIdInWithItems(trendingIds)
                val setIdOrder = trendingIds.withIndex().associate { (index, id) -> id to index }
                val ordered = sets
                    .filter { it.status == ContentStatus.APPROVED && spiceFilter(it) }
                    .sortedBy { setIdOrder[it.setId] ?: Int.MAX_VALUE }
                    .take(SECTION_LIMIT)
                toFeedItemsWithStats(ordered)
            } else {
                // 폴백: SetStats 기반 트렌딩
                val since = LocalDateTime.now().minusHours(24)
                val scoredIds = setStatsRepository.findSetIdsTrending(
                    ContentStatus.APPROVED, since, null, null,
                    PageRequest.of(0, SECTION_LIMIT),
                )
                val sets = fetchScoredSets(scoredIds, {
                    contentSetRepository.findFeedTrending(ContentStatus.APPROVED, since)
                }, SECTION_LIMIT, spiceFilter)
                toFeedItemsWithStats(sets)
            }
        }
    }

    private fun buildByCategory(
        user: User?,
        spiceFilter: (ContentSet) -> Boolean,
        spiceTier: String,
    ): FeedSectionResponse {
        val type = FeedSectionType.BY_CATEGORY
        val categories = user?.let { resolveUserInterests(it) }

        if (!categories.isNullOrEmpty()) {
            val scoredIds = setStatsRepository.findSetIdsByCategory(
                ContentStatus.APPROVED, categories,
                PageRequest.of(0, SECTION_LIMIT),
            )
            val sets = fetchScoredSets(scoredIds, {
                contentSetRepository.findFeedByCategories(ContentStatus.APPROVED, categories)
            }, SECTION_LIMIT, spiceFilter)
            return FeedSectionResponse(
                sectionType = type,
                title = resolveSectionTitle(type),
                items = toFeedItemsWithStats(sets),
            )
        }

        return buildCachedSection(type, spiceTier) {
            val scoredIds = setStatsRepository.findSetIdsByPopularity(
                ContentStatus.APPROVED, null, null, null,
                PageRequest.of(0, SECTION_LIMIT),
            )
            val sets = fetchScoredSets(scoredIds, {
                contentSetRepository.findFeedDefault(ContentStatus.APPROVED)
            }, SECTION_LIMIT, spiceFilter)
            toFeedItemsWithStats(sets)
        }
    }

    /**
     * Two-Query 패턴 핵심: scoredIds로 엔티티 조회 → 순서 복원 → spiceFilter 적용 → 부족하면 폴백 추가
     */
    private fun fetchScoredSets(
        scoredIds: List<UUID>,
        fallbackLoader: () -> List<ContentSet>,
        limit: Int,
        spiceFilter: (ContentSet) -> Boolean = { true },
    ): List<ContentSet> {
        if (scoredIds.isEmpty()) return fallbackLoader().filter(spiceFilter).take(limit)

        val scoredSets = contentSetRepository.findAllBySetIdInWithItems(scoredIds)
        val setIdOrder = scoredIds.withIndex().associate { (index, id) -> id to index }
        val ordered = scoredSets.filter(spiceFilter).sortedBy { setIdOrder[it.setId] ?: Int.MAX_VALUE }

        if (ordered.size >= limit) return ordered.take(limit)

        val scoredIdSet = scoredIds.toSet()
        val remaining = fallbackLoader().filter { it.setId !in scoredIdSet && spiceFilter(it) }
        return (ordered + remaining).take(limit)
    }

    /**
     * SetStats에서 participantsCount, controversyScore 일괄 조회하여 FeedItemResponse 생성
     */
    private fun toFeedItemsWithStats(contentSets: List<ContentSet>): List<FeedItemResponse> {
        if (contentSets.isEmpty()) return emptyList()

        val setIds = contentSets.mapNotNull { it.setId }
        val statsMap = if (setIds.isNotEmpty()) {
            setStatsRepository.findSetScoresBySetIds(setIds)
                .associateBy { it.getSetId() }
        } else {
            emptyMap()
        }

        return contentSets.map { cs ->
            val stats = statsMap[cs.setId]
            FeedItemResponse.from(
                contentSet = cs,
                participantsCount = stats?.getTotalMatchups()
                    ?: (redisService.get("vote:total:${cs.setId}")?.toLongOrNull() ?: 0L),
                controversyScore = stats?.getAvgControversy() ?: 0.0,
            )
        }
    }

    private fun buildCachedSection(
        type: FeedSectionType,
        spiceTier: String = "all",
        loader: () -> List<FeedItemResponse>,
    ): FeedSectionResponse {
        val cacheKey = "${type.name.lowercase()}:$spiceTier"

        val cached = redisService.getFeedCache(cacheKey)
        if (cached != null) {
            val items: List<FeedItemResponse> = objectMapper.readValue(
                cached, object : TypeReference<List<FeedItemResponse>>() {},
            )
            return FeedSectionResponse(sectionType = type, title = resolveSectionTitle(type), items = items)
        }

        val items = loader()

        try {
            redisService.setFeedCache(cacheKey, objectMapper.writeValueAsString(items))
        } catch (_: Exception) {
            // Cache failure is non-critical
        }

        return FeedSectionResponse(sectionType = type, title = type.title, items = items)
    }

    private fun resolveUserInterests(user: User): List<String>? {
        val interests = user.interests ?: return null
        return try {
            objectMapper.readValue(interests, object : TypeReference<List<String>>() {})
        } catch (_: Exception) {
            null
        }
    }

    private fun resolveSectionTitle(type: FeedSectionType): String {
        val key = "feed.${type.name.lowercase()}"
        return messageService.get(key)
    }
}
