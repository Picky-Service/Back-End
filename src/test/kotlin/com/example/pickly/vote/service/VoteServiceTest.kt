package com.example.pickly.vote.service

import com.example.pickly.common.domain.SpiceLevel
import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.domain.Item
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.infrastructure.event.EventLoggingService
import com.example.pickly.infrastructure.redis.RedisService
import com.example.pickly.user.domain.User
import com.example.pickly.user.repository.UserRepository
import com.example.pickly.vote.domain.Vote
import com.example.pickly.vote.dto.RankingVoteRequest
import com.example.pickly.vote.dto.VoteRequest
import com.example.pickly.vote.repository.VoteRepository
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.just
import io.mockk.runs
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Optional
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@ExtendWith(MockKExtension::class)
class VoteServiceTest {

    @MockK
    lateinit var contentSetRepository: ContentSetRepository

    @MockK
    lateinit var voteRepository: VoteRepository

    @MockK
    lateinit var userRepository: UserRepository

    @MockK
    lateinit var redisService: RedisService

    @MockK
    lateinit var eventLoggingService: EventLoggingService

    @InjectMockKs
    lateinit var voteService: VoteService

    private val testUserId = UUID.randomUUID()
    private val testSetId = UUID.randomUUID()

    private fun createTestUser(
        userId: UUID = testUserId,
        lastActiveDate: LocalDate? = null,
        streakCount: Int = 0,
    ): User {
        val user = User(
            provider = "google",
            providerId = "google-sub-123",
            email = "test@test.com",
            nickname = "tester",
        )
        val field = User::class.java.getDeclaredField("userId")
        field.isAccessible = true
        field.set(user, userId)
        user.lastActiveDate = lastActiveDate
        user.streakCount = streakCount
        return user
    }

    private fun createTestContentSet(
        setId: UUID = testSetId,
        type: ContentType = ContentType.WORLDCUP,
        status: ContentStatus = ContentStatus.APPROVED,
        itemCount: Int = 16,
    ): ContentSet {
        val contentSet = ContentSet(
            type = type,
            title = "Test Set",
            category = "entertainment",
            spiceLevel = SpiceLevel.MILD,
            language = "ko",
            status = status,
            createdBy = UUID.randomUUID(),
        )
        val setIdField = ContentSet::class.java.getDeclaredField("setId")
        setIdField.isAccessible = true
        setIdField.set(contentSet, setId)

        repeat(itemCount) { i ->
            val item = Item(
                contentSet = contentSet,
                text = "Item $i",
                position = i,
            )
            val itemIdField = Item::class.java.getDeclaredField("itemId")
            itemIdField.isAccessible = true
            itemIdField.set(item, UUID.randomUUID())
            contentSet.items.add(item)
        }

        return contentSet
    }

    private fun stubRedisForVote(setId: UUID, contentSet: ContentSet) {
        every { redisService.incrementVoteCount(setId, any<UUID>()) } returns 1L
        every { redisService.incrementTotalVotes(setId) } returns 1L
        every { redisService.incrementTrendingScore(setId) } just runs
        every { redisService.getTotalVotes(setId) } returns 1L
        contentSet.items.forEach { item ->
            every { redisService.getVoteCount(setId, item.itemId!!) } returns 0L
        }
        every { eventLoggingService.logVote(any(), any(), any(), any()) } just runs
    }

    @Test
    fun `월드컵 투표 성공`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet(type = ContentType.WORLDCUP)
        val winnerId = contentSet.items[0].itemId!!
        val loserId = contentSet.items[1].itemId!!
        val voteId = UUID.randomUUID()

        val request = VoteRequest(
            setId = testSetId,
            round = 16,
            matchNumber = 1,
            winnerItemId = winnerId,
            loserItemId = loserId,
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet
        every {
            voteRepository.existsByUserAndContentSetAndRoundAndMatchNumber(user, contentSet, 16, 1)
        } returns false
        every { voteRepository.save(any<Vote>()) } answers {
            val vote = firstArg<Vote>()
            val voteIdField = Vote::class.java.getDeclaredField("voteId")
            voteIdField.isAccessible = true
            voteIdField.set(vote, voteId)
            vote
        }
        stubRedisForVote(testSetId, contentSet)
        // Override the winner's vote count to reflect the new vote
        every { redisService.getVoteCount(testSetId, winnerId) } returns 1L

        // when
        val result = voteService.vote(testUserId, request)

        // then
        assertNotNull(result)
        assertEquals(voteId, result.voteId)
        verify { redisService.incrementVoteCount(testSetId, winnerId) }
        verify { redisService.incrementTotalVotes(testSetId) }
    }

    @Test
    fun `밸런스 투표 성공`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet(type = ContentType.BALANCE, itemCount = 2)
        val winnerId = contentSet.items[0].itemId!!
        val loserId = contentSet.items[1].itemId!!
        val voteId = UUID.randomUUID()

        val request = VoteRequest(
            setId = testSetId,
            winnerItemId = winnerId,
            loserItemId = loserId,
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet
        every { voteRepository.existsByUserAndContentSet(user, contentSet) } returns false
        every { voteRepository.save(any<Vote>()) } answers {
            val vote = firstArg<Vote>()
            val voteIdField = Vote::class.java.getDeclaredField("voteId")
            voteIdField.isAccessible = true
            voteIdField.set(vote, voteId)
            vote
        }
        stubRedisForVote(testSetId, contentSet)
        every { redisService.getVoteCount(testSetId, winnerId) } returns 1L

        // when
        val result = voteService.vote(testUserId, request)

        // then
        assertNotNull(result)
        assertEquals(voteId, result.voteId)
    }

    @Test
    fun `중복 투표 - 월드컵 같은 라운드+매치`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet(type = ContentType.WORLDCUP)
        val winnerId = contentSet.items[0].itemId!!
        val loserId = contentSet.items[1].itemId!!

        val request = VoteRequest(
            setId = testSetId,
            round = 16,
            matchNumber = 1,
            winnerItemId = winnerId,
            loserItemId = loserId,
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet
        every {
            voteRepository.existsByUserAndContentSetAndRoundAndMatchNumber(user, contentSet, 16, 1)
        } returns true

        // when & then
        val ex = assertThrows<BusinessException> {
            voteService.vote(testUserId, request)
        }
        assertEquals(ErrorCode.ALREADY_VOTED, ex.errorCode)
    }

    @Test
    fun `중복 투표 - 밸런스 같은 세트`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet(type = ContentType.BALANCE, itemCount = 2)
        val winnerId = contentSet.items[0].itemId!!
        val loserId = contentSet.items[1].itemId!!

        val request = VoteRequest(
            setId = testSetId,
            winnerItemId = winnerId,
            loserItemId = loserId,
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet
        every { voteRepository.existsByUserAndContentSet(user, contentSet) } returns true

        // when & then
        val ex = assertThrows<BusinessException> {
            voteService.vote(testUserId, request)
        }
        assertEquals(ErrorCode.ALREADY_VOTED, ex.errorCode)
    }

    @Test
    fun `존재하지 않는 set`() {
        // given
        val user = createTestUser()
        val request = VoteRequest(
            setId = testSetId,
            winnerItemId = UUID.randomUUID(),
            loserItemId = UUID.randomUUID(),
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findByIdWithItems(testSetId) } returns null

        // when & then
        val ex = assertThrows<BusinessException> {
            voteService.vote(testUserId, request)
        }
        assertEquals(ErrorCode.CONTENT_NOT_FOUND, ex.errorCode)
    }

    @Test
    fun `비승인 set에 투표 불가`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet(status = ContentStatus.PENDING)
        val winnerId = contentSet.items[0].itemId!!
        val loserId = contentSet.items[1].itemId!!

        val request = VoteRequest(
            setId = testSetId,
            winnerItemId = winnerId,
            loserItemId = loserId,
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet

        // when & then
        val ex = assertThrows<BusinessException> {
            voteService.vote(testUserId, request)
        }
        assertEquals(ErrorCode.CONTENT_NOT_FOUND, ex.errorCode)
    }

    @Test
    fun `잘못된 item - set에 속하지 않음`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet(type = ContentType.BALANCE, itemCount = 2)
        val validItemId = contentSet.items[0].itemId!!
        val invalidItemId = UUID.randomUUID() // not in the set

        val request = VoteRequest(
            setId = testSetId,
            winnerItemId = invalidItemId,
            loserItemId = validItemId,
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet

        // when & then
        val ex = assertThrows<BusinessException> {
            voteService.vote(testUserId, request)
        }
        assertEquals(ErrorCode.INVALID_INPUT, ex.errorCode)
    }

    @Test
    fun `같은 item에 투표 불가`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet(type = ContentType.BALANCE, itemCount = 2)
        val sameItemId = contentSet.items[0].itemId!!

        val request = VoteRequest(
            setId = testSetId,
            winnerItemId = sameItemId,
            loserItemId = sameItemId,
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet

        // when & then
        val ex = assertThrows<BusinessException> {
            voteService.vote(testUserId, request)
        }
        assertEquals(ErrorCode.INVALID_INPUT, ex.errorCode)
    }

    @Test
    fun `월드컵 완주 시 completion 증가`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet(type = ContentType.WORLDCUP)
        val winnerId = contentSet.items[0].itemId!!
        val loserId = contentSet.items[1].itemId!!
        val voteId = UUID.randomUUID()

        // Final round: round=1, matchNumber=1
        val request = VoteRequest(
            setId = testSetId,
            round = 1,
            matchNumber = 1,
            winnerItemId = winnerId,
            loserItemId = loserId,
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet
        every {
            voteRepository.existsByUserAndContentSetAndRoundAndMatchNumber(user, contentSet, 1, 1)
        } returns false
        every { voteRepository.save(any<Vote>()) } answers {
            val vote = firstArg<Vote>()
            val voteIdField = Vote::class.java.getDeclaredField("voteId")
            voteIdField.isAccessible = true
            voteIdField.set(vote, voteId)
            vote
        }
        stubRedisForVote(testSetId, contentSet)
        every { redisService.getVoteCount(testSetId, winnerId) } returns 1L
        every { redisService.incrementCompletion(testSetId) } returns 1L

        // when
        voteService.vote(testUserId, request)

        // then
        verify { redisService.incrementCompletion(testSetId) }
    }

    @Test
    fun `스트릭 업데이트 - 어제 활동`() {
        // given
        val todayUtc = LocalDate.now(ZoneOffset.UTC)
        val yesterday = todayUtc.minusDays(1)
        val user = createTestUser(lastActiveDate = yesterday, streakCount = 3)
        val contentSet = createTestContentSet(type = ContentType.BALANCE, itemCount = 2)
        val winnerId = contentSet.items[0].itemId!!
        val loserId = contentSet.items[1].itemId!!
        val voteId = UUID.randomUUID()

        val request = VoteRequest(
            setId = testSetId,
            winnerItemId = winnerId,
            loserItemId = loserId,
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet
        every { voteRepository.existsByUserAndContentSet(user, contentSet) } returns false
        every { voteRepository.save(any<Vote>()) } answers {
            val vote = firstArg<Vote>()
            val voteIdField = Vote::class.java.getDeclaredField("voteId")
            voteIdField.isAccessible = true
            voteIdField.set(vote, voteId)
            vote
        }
        stubRedisForVote(testSetId, contentSet)
        every { redisService.getVoteCount(testSetId, winnerId) } returns 1L

        // when
        voteService.vote(testUserId, request)

        // then: streak should increase from 3 to 4
        assertEquals(4, user.streakCount)
        assertEquals(todayUtc, user.lastActiveDate)
    }

    @Test
    fun `랭킹 타입은 vote()에서 거부`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet(type = ContentType.RANKING, itemCount = 5)
        val winnerId = contentSet.items[0].itemId!!
        val loserId = contentSet.items[1].itemId!!

        val request = VoteRequest(
            setId = testSetId,
            winnerItemId = winnerId,
            loserItemId = loserId,
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet

        // when & then
        val ex = assertThrows<BusinessException> {
            voteService.vote(testUserId, request)
        }
        assertEquals(ErrorCode.INVALID_INPUT, ex.errorCode)
    }

    @Test
    fun `랭킹 투표 성공`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet(type = ContentType.RANKING, itemCount = 5)
        val rankedItemIds = contentSet.items.map { it.itemId!! }
        val voteId = UUID.randomUUID()

        val request = RankingVoteRequest(
            setId = testSetId,
            rankedItemIds = rankedItemIds,
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet
        every { voteRepository.existsByUserAndContentSet(user, contentSet) } returns false
        every { voteRepository.save(any<Vote>()) } answers {
            val vote = firstArg<Vote>()
            val voteIdField = Vote::class.java.getDeclaredField("voteId")
            voteIdField.isAccessible = true
            voteIdField.set(vote, voteId)
            vote
        }
        stubRedisForVote(testSetId, contentSet)
        every { redisService.incrementCompletion(testSetId) } returns 1L

        // when
        val result = voteService.rankingVote(testUserId, request)

        // then
        assertNotNull(result)
        assertEquals(voteId, result.voteId)
        // 5개 아이템 → C(5,2) = 10개 쌍별 비교
        verify(exactly = 10) { voteRepository.save(any<Vote>()) }
        verify { redisService.incrementCompletion(testSetId) }
        verify { redisService.incrementTrendingScore(testSetId) }
    }

    @Test
    fun `랭킹 중복 투표 거부`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet(type = ContentType.RANKING, itemCount = 5)
        val rankedItemIds = contentSet.items.map { it.itemId!! }

        val request = RankingVoteRequest(
            setId = testSetId,
            rankedItemIds = rankedItemIds,
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet
        every { voteRepository.existsByUserAndContentSet(user, contentSet) } returns true

        // when & then
        val ex = assertThrows<BusinessException> {
            voteService.rankingVote(testUserId, request)
        }
        assertEquals(ErrorCode.ALREADY_VOTED, ex.errorCode)
    }

    @Test
    fun `랭킹 불완전 순위 거부`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet(type = ContentType.RANKING, itemCount = 5)
        // 3개만 제출 (5개 중)
        val partialItemIds = contentSet.items.take(3).map { it.itemId!! }

        val request = RankingVoteRequest(
            setId = testSetId,
            rankedItemIds = partialItemIds,
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet

        // when & then
        val ex = assertThrows<BusinessException> {
            voteService.rankingVote(testUserId, request)
        }
        assertEquals(ErrorCode.INVALID_ITEM_COUNT, ex.errorCode)
    }
}
