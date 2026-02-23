package com.example.pickly.feed.service

import com.example.pickly.common.domain.SpiceLevel
import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.domain.Item
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.content.repository.SetStatsRepository
import com.example.pickly.feed.domain.FeedSectionType
import com.example.pickly.infrastructure.redis.RedisService
import com.example.pickly.user.domain.User
import com.example.pickly.user.repository.UserRepository
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.ObjectMapper
import java.time.LocalDateTime
import java.util.Optional
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@ExtendWith(MockKExtension::class)
class FeedServiceTest {

    @MockK
    lateinit var contentSetRepository: ContentSetRepository

    @MockK
    lateinit var setStatsRepository: SetStatsRepository

    @MockK
    lateinit var userRepository: UserRepository

    @MockK
    lateinit var redisService: RedisService

    @MockK
    lateinit var objectMapper: ObjectMapper

    @InjectMockKs
    lateinit var feedService: FeedService

    private val testUserId = UUID.randomUUID()

    private fun createTestContentSet(
        type: ContentType = ContentType.WORLDCUP,
        title: String = "Test Set",
    ): ContentSet {
        val setId = UUID.randomUUID()
        val contentSet = ContentSet(
            type = type,
            title = title,
            category = "entertainment",
            spiceLevel = SpiceLevel.MILD,
            language = "ko",
            status = ContentStatus.APPROVED,
            createdBy = UUID.randomUUID(),
        )
        val setIdField = ContentSet::class.java.getDeclaredField("setId")
        setIdField.isAccessible = true
        setIdField.set(contentSet, setId)

        // Add one item so FeedItemResponse.from works
        val item = Item(contentSet = contentSet, text = "Item 0", position = 0)
        val itemIdField = Item::class.java.getDeclaredField("itemId")
        itemIdField.isAccessible = true
        itemIdField.set(item, UUID.randomUUID())
        contentSet.items.add(item)

        return contentSet
    }

    private fun stubNoCacheForAllSections() {
        every { redisService.getFeedCache(any()) } returns null
        every { redisService.setFeedCache(any(), any()) } returns Unit
    }

    private fun stubRedisParticipants() {
        every { redisService.get(match { it.startsWith("vote:total:") }) } returns "42"
    }

    /** SetStats 집계 쿼리가 빈 결과를 반환 → 폴백 경로 */
    private fun stubEmptySetStats() {
        every { setStatsRepository.findSetIdsTodaysWorldcup(any(), any(), any(), any()) } returns emptyList()
        every { setStatsRepository.findSetIdsByControversy(any(), any(), any(), any(), any()) } returns emptyList()
        every { setStatsRepository.findSetIdsTrending(any(), any(), any(), any(), any()) } returns emptyList()
        every { setStatsRepository.findSetIdsByPopularity(any(), any(), any(), any(), any()) } returns emptyList()
        every { setStatsRepository.findSetIdsByCategory(any(), any(), any()) } returns emptyList()
        every { setStatsRepository.findSetScoresBySetIds(any()) } returns emptyList()
        // Phase 2: Redis 트렌딩 velocity
        every { redisService.getTrendingSetIds(any()) } returns emptyList()
    }

    @Test
    fun `피드 조회 - 4개 섹션 반환`() {
        // given
        val worldcupSet = createTestContentSet(ContentType.WORLDCUP)
        val balanceSet = createTestContentSet(ContentType.BALANCE)

        stubNoCacheForAllSections()
        stubRedisParticipants()
        stubEmptySetStats()

        every {
            contentSetRepository.findFeedByStatusAndTypeAfter(ContentStatus.APPROVED, ContentType.WORLDCUP, any<LocalDateTime>())
        } returns listOf(worldcupSet)

        every {
            contentSetRepository.findFeedHotDebates(ContentStatus.APPROVED, ContentType.BALANCE)
        } returns listOf(balanceSet)

        every {
            contentSetRepository.findFeedTrending(ContentStatus.APPROVED, any<LocalDateTime>())
        } returns listOf(worldcupSet)

        every {
            contentSetRepository.findFeedDefault(ContentStatus.APPROVED)
        } returns listOf(worldcupSet, balanceSet)

        every { objectMapper.writeValueAsString(any()) } returns "[]"

        // when
        val result = feedService.getFeed(null)

        // then
        assertNotNull(result)
        assertEquals(4, result.sections.size)
        assertEquals(FeedSectionType.TODAYS_WORLDCUP, result.sections[0].sectionType)
        assertEquals(FeedSectionType.HOT_DEBATES, result.sections[1].sectionType)
        assertEquals(FeedSectionType.TRENDING, result.sections[2].sectionType)
        assertEquals(FeedSectionType.BY_CATEGORY, result.sections[3].sectionType)
    }

    @Test
    fun `오늘의 월드컵 - WORLDCUP 타입만`() {
        // given
        val worldcupSet = createTestContentSet(ContentType.WORLDCUP, "Best Food WC")

        stubNoCacheForAllSections()
        stubRedisParticipants()
        stubEmptySetStats()

        every {
            contentSetRepository.findFeedByStatusAndTypeAfter(ContentStatus.APPROVED, ContentType.WORLDCUP, any<LocalDateTime>())
        } returns listOf(worldcupSet)

        every {
            contentSetRepository.findFeedHotDebates(ContentStatus.APPROVED, ContentType.BALANCE)
        } returns emptyList()

        every {
            contentSetRepository.findFeedTrending(ContentStatus.APPROVED, any<LocalDateTime>())
        } returns emptyList()

        every {
            contentSetRepository.findFeedDefault(ContentStatus.APPROVED)
        } returns emptyList()

        every { objectMapper.writeValueAsString(any()) } returns "[]"

        // when
        val result = feedService.getFeed(null)

        // then
        val todaysSection = result.sections.first { it.sectionType == FeedSectionType.TODAYS_WORLDCUP }
        assertEquals(1, todaysSection.items.size)
        assertEquals("Best Food WC", todaysSection.items[0].title)
    }

    @Test
    fun `핫한 논쟁 - controversy score 기반 정렬`() {
        // given
        val balanceSet = createTestContentSet(ContentType.BALANCE, "Hot Debate")

        stubNoCacheForAllSections()
        stubRedisParticipants()
        stubEmptySetStats()

        every {
            contentSetRepository.findFeedByStatusAndTypeAfter(ContentStatus.APPROVED, ContentType.WORLDCUP, any<LocalDateTime>())
        } returns emptyList()

        every {
            contentSetRepository.findFeedHotDebates(ContentStatus.APPROVED, ContentType.BALANCE)
        } returns listOf(balanceSet)

        every {
            contentSetRepository.findFeedTrending(ContentStatus.APPROVED, any<LocalDateTime>())
        } returns emptyList()

        every {
            contentSetRepository.findFeedDefault(ContentStatus.APPROVED)
        } returns emptyList()

        every { objectMapper.writeValueAsString(any()) } returns "[]"

        // when
        val result = feedService.getFeed(null)

        // then
        val hotSection = result.sections.first { it.sectionType == FeedSectionType.HOT_DEBATES }
        assertEquals(1, hotSection.items.size)

        verify {
            setStatsRepository.findSetIdsByControversy(ContentStatus.APPROVED, null, null, null, any())
        }
    }

    @Test
    fun `급상승 - 24h 이내`() {
        // given
        val trendingSet = createTestContentSet(ContentType.WORLDCUP, "Trending Now")

        stubNoCacheForAllSections()
        stubRedisParticipants()
        stubEmptySetStats()

        every {
            contentSetRepository.findFeedByStatusAndTypeAfter(ContentStatus.APPROVED, ContentType.WORLDCUP, any<LocalDateTime>())
        } returns emptyList()

        every {
            contentSetRepository.findFeedHotDebates(ContentStatus.APPROVED, ContentType.BALANCE)
        } returns emptyList()

        every {
            contentSetRepository.findFeedTrending(ContentStatus.APPROVED, any<LocalDateTime>())
        } returns listOf(trendingSet)

        every {
            contentSetRepository.findFeedDefault(ContentStatus.APPROVED)
        } returns emptyList()

        every { objectMapper.writeValueAsString(any()) } returns "[]"

        // when
        val result = feedService.getFeed(null)

        // then
        val trendingSection = result.sections.first { it.sectionType == FeedSectionType.TRENDING }
        assertEquals(1, trendingSection.items.size)
        assertEquals("Trending Now", trendingSection.items[0].title)
    }

    @Test
    fun `카테고리별 - 인증 시 interests 기반`() {
        // given
        val user = User(
            provider = "google",
            providerId = "sub-123",
            email = "test@test.com",
            nickname = "tester",
        )
        val userIdField = User::class.java.getDeclaredField("userId")
        userIdField.isAccessible = true
        userIdField.set(user, testUserId)
        user.interests = """["music","food"]"""

        val catSet = createTestContentSet(ContentType.BALANCE, "Category Set")

        stubNoCacheForAllSections()
        stubRedisParticipants()
        stubEmptySetStats()

        every {
            contentSetRepository.findFeedByStatusAndTypeAfter(ContentStatus.APPROVED, ContentType.WORLDCUP, any<LocalDateTime>())
        } returns emptyList()

        every {
            contentSetRepository.findFeedHotDebates(ContentStatus.APPROVED, ContentType.BALANCE)
        } returns emptyList()

        every {
            contentSetRepository.findFeedTrending(ContentStatus.APPROVED, any<LocalDateTime>())
        } returns emptyList()

        every { objectMapper.writeValueAsString(any()) } returns "[]"

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { objectMapper.readValue("""["music","food"]""", any<TypeReference<List<String>>>()) } returns listOf("music", "food")
        every {
            contentSetRepository.findFeedByCategories(ContentStatus.APPROVED, listOf("music", "food"))
        } returns listOf(catSet)

        // when
        val result = feedService.getFeed(testUserId)

        // then
        val catSection = result.sections.first { it.sectionType == FeedSectionType.BY_CATEGORY }
        assertEquals(1, catSection.items.size)
        assertEquals("Category Set", catSection.items[0].title)
    }

    @Test
    fun `카테고리별 - 비인증 시 기본 피드`() {
        // given
        val defaultSet = createTestContentSet(ContentType.WORLDCUP, "Default Feed")

        stubNoCacheForAllSections()
        stubRedisParticipants()
        stubEmptySetStats()

        every {
            contentSetRepository.findFeedByStatusAndTypeAfter(ContentStatus.APPROVED, ContentType.WORLDCUP, any<LocalDateTime>())
        } returns emptyList()

        every {
            contentSetRepository.findFeedHotDebates(ContentStatus.APPROVED, ContentType.BALANCE)
        } returns emptyList()

        every {
            contentSetRepository.findFeedTrending(ContentStatus.APPROVED, any<LocalDateTime>())
        } returns emptyList()

        every {
            contentSetRepository.findFeedDefault(ContentStatus.APPROVED)
        } returns listOf(defaultSet)

        every { objectMapper.writeValueAsString(any()) } returns "[]"

        // when: userId=null means unauthenticated
        val result = feedService.getFeed(null)

        // then
        val catSection = result.sections.first { it.sectionType == FeedSectionType.BY_CATEGORY }
        assertEquals(1, catSection.items.size)

        verify { contentSetRepository.findFeedDefault(ContentStatus.APPROVED) }
    }

    @Test
    fun `Redis 캐시 히트`() {
        // given
        val cachedJson = """[{"setId":"${UUID.randomUUID()}","type":"WORLDCUP","title":"Cached","category":"test","thumbnailUrl":null,"participantsCount":10,"controversyScore":0.5}]"""

        // TODAYS_WORLDCUP cache hit (spiceTier=all for null userId)
        every { redisService.getFeedCache("todays_worldcup:all") } returns cachedJson
        every { objectMapper.readValue(cachedJson, any<TypeReference<*>>()) } returns emptyList<Any>()

        // Other sections: no cache, empty results
        every { redisService.getFeedCache("hot_debates:all") } returns null
        every { redisService.getFeedCache("trending:all") } returns null
        every { redisService.getFeedCache("by_category:all") } returns null
        every { redisService.setFeedCache(any(), any()) } returns Unit
        every { redisService.getTrendingSetIds(any()) } returns emptyList()

        stubEmptySetStats()

        every {
            contentSetRepository.findFeedHotDebates(ContentStatus.APPROVED, ContentType.BALANCE)
        } returns emptyList()

        every {
            contentSetRepository.findFeedTrending(ContentStatus.APPROVED, any<LocalDateTime>())
        } returns emptyList()

        every {
            contentSetRepository.findFeedDefault(ContentStatus.APPROVED)
        } returns emptyList()

        every { objectMapper.writeValueAsString(any()) } returns "[]"

        // when
        val result = feedService.getFeed(null)

        // then: should NOT call the DB for todays_worldcup section
        verify(exactly = 0) {
            contentSetRepository.findFeedByStatusAndTypeAfter(any(), any(), any())
        }
        assertNotNull(result)
    }

    @Test
    fun `Redis 캐시 미스`() {
        // given
        val worldcupSet = createTestContentSet(ContentType.WORLDCUP)

        stubNoCacheForAllSections()
        stubRedisParticipants()
        stubEmptySetStats()

        every {
            contentSetRepository.findFeedByStatusAndTypeAfter(ContentStatus.APPROVED, ContentType.WORLDCUP, any<LocalDateTime>())
        } returns listOf(worldcupSet)

        every {
            contentSetRepository.findFeedHotDebates(ContentStatus.APPROVED, ContentType.BALANCE)
        } returns emptyList()

        every {
            contentSetRepository.findFeedTrending(ContentStatus.APPROVED, any<LocalDateTime>())
        } returns emptyList()

        every {
            contentSetRepository.findFeedDefault(ContentStatus.APPROVED)
        } returns emptyList()

        every { objectMapper.writeValueAsString(any()) } returns "[]"

        // when
        feedService.getFeed(null)

        // then: cache miss triggers DB query and cache set
        verify { contentSetRepository.findFeedByStatusAndTypeAfter(ContentStatus.APPROVED, ContentType.WORLDCUP, any()) }
        verify { redisService.setFeedCache("todays_worldcup:all", any()) }
    }

    @Test
    fun `scored path - SetStats 있을 때 스코어 기반 정렬`() {
        // given
        val set1 = createTestContentSet(ContentType.WORLDCUP, "Popular Set")
        val set1Id = set1.setId!!

        stubNoCacheForAllSections()

        // Redis 트렌딩 velocity
        every { redisService.getTrendingSetIds(any()) } returns emptyList()

        // Todays worldcup: scored path returns set1
        every {
            setStatsRepository.findSetIdsTodaysWorldcup(any(), any(), any(), any())
        } returns listOf(set1Id)

        every {
            contentSetRepository.findAllBySetIdInWithItems(listOf(set1Id))
        } returns listOf(set1)

        every {
            setStatsRepository.findSetScoresBySetIds(listOf(set1Id))
        } returns emptyList()

        // Other sections: empty
        every { setStatsRepository.findSetIdsByControversy(any(), any(), any(), any(), any()) } returns emptyList()
        every { setStatsRepository.findSetIdsTrending(any(), any(), any(), any(), any()) } returns emptyList()
        every { setStatsRepository.findSetIdsByPopularity(any(), any(), any(), any(), any()) } returns emptyList()
        every { setStatsRepository.findSetScoresBySetIds(emptyList()) } returns emptyList()

        every {
            contentSetRepository.findFeedHotDebates(ContentStatus.APPROVED, ContentType.BALANCE)
        } returns emptyList()

        every {
            contentSetRepository.findFeedTrending(ContentStatus.APPROVED, any<LocalDateTime>())
        } returns emptyList()

        every {
            contentSetRepository.findFeedDefault(ContentStatus.APPROVED)
        } returns emptyList()

        stubRedisParticipants()
        every { objectMapper.writeValueAsString(any()) } returns "[]"

        // when
        val result = feedService.getFeed(null)

        // then: scored path used for todays_worldcup
        val todaysSection = result.sections.first { it.sectionType == FeedSectionType.TODAYS_WORLDCUP }
        assertEquals(1, todaysSection.items.size)
        assertEquals("Popular Set", todaysSection.items[0].title)

        verify { contentSetRepository.findAllBySetIdInWithItems(listOf(set1Id)) }
    }

    @Test
    fun `SpiceLevel MILD - HOT 콘텐츠 필터링`() {
        // given: MILD 유저
        val user = User(
            provider = "google",
            providerId = "sub-mild",
            email = "mild@test.com",
            nickname = "mild_user",
        )
        val userIdField = User::class.java.getDeclaredField("userId")
        userIdField.isAccessible = true
        userIdField.set(user, testUserId)
        user.spiceLevel = SpiceLevel.MILD

        // MILD 콘텐츠 (보여야 함)
        val mildSet = ContentSet(
            type = ContentType.WORLDCUP,
            title = "Mild Set",
            category = "entertainment",
            spiceLevel = SpiceLevel.MILD,
            language = "ko",
            status = ContentStatus.APPROVED,
            createdBy = UUID.randomUUID(),
        )
        val mildSetId = UUID.randomUUID()
        val mildSetIdField = ContentSet::class.java.getDeclaredField("setId")
        mildSetIdField.isAccessible = true
        mildSetIdField.set(mildSet, mildSetId)
        val mildItem = Item(contentSet = mildSet, text = "Mild Item", position = 0)
        val mildItemIdField = Item::class.java.getDeclaredField("itemId")
        mildItemIdField.isAccessible = true
        mildItemIdField.set(mildItem, UUID.randomUUID())
        mildSet.items.add(mildItem)

        // HOT 콘텐츠 (필터링되어야 함)
        val hotSet = ContentSet(
            type = ContentType.WORLDCUP,
            title = "Hot Set",
            category = "entertainment",
            spiceLevel = SpiceLevel.HOT,
            language = "ko",
            status = ContentStatus.APPROVED,
            createdBy = UUID.randomUUID(),
        )
        val hotSetId = UUID.randomUUID()
        val hotSetIdField = ContentSet::class.java.getDeclaredField("setId")
        hotSetIdField.isAccessible = true
        hotSetIdField.set(hotSet, hotSetId)
        val hotItem = Item(contentSet = hotSet, text = "Hot Item", position = 0)
        val hotItemIdField = Item::class.java.getDeclaredField("itemId")
        hotItemIdField.isAccessible = true
        hotItemIdField.set(hotItem, UUID.randomUUID())
        hotSet.items.add(hotItem)

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        stubNoCacheForAllSections()
        stubRedisParticipants()
        stubEmptySetStats()

        // 폴백으로 MILD + HOT 모두 반환
        every {
            contentSetRepository.findFeedByStatusAndTypeAfter(ContentStatus.APPROVED, ContentType.WORLDCUP, any<LocalDateTime>())
        } returns listOf(mildSet, hotSet)

        every {
            contentSetRepository.findFeedHotDebates(ContentStatus.APPROVED, ContentType.BALANCE)
        } returns listOf(hotSet, mildSet)

        every {
            contentSetRepository.findFeedTrending(ContentStatus.APPROVED, any<LocalDateTime>())
        } returns listOf(hotSet, mildSet)

        every {
            contentSetRepository.findFeedDefault(ContentStatus.APPROVED)
        } returns listOf(hotSet, mildSet)

        every { objectMapper.writeValueAsString(any()) } returns "[]"
        every { objectMapper.readValue(any<String>(), any<TypeReference<List<String>>>()) } returns null

        // when
        val result = feedService.getFeed(testUserId)

        // then: HOT 콘텐츠가 필터링되어 모든 섹션에서 MILD만 남아야 함
        result.sections.forEach { section ->
            section.items.forEach { item ->
                assertEquals("Mild Set", item.title, "섹션 ${section.sectionType}에 HOT 콘텐츠가 포함됨")
            }
        }
    }
}
