package com.example.pickly.content.service

import com.example.pickly.common.domain.SpiceLevel
import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.domain.Item
import com.example.pickly.content.dto.CreateContentSetRequest
import com.example.pickly.content.dto.CreateItemRequest
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.user.domain.User
import com.example.pickly.user.repository.UserRepository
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
class ContentServiceTest {

    @MockK
    lateinit var contentSetRepository: ContentSetRepository

    @MockK
    lateinit var userRepository: UserRepository

    @MockK
    lateinit var contentFilterService: ContentFilterService

    @MockK
    lateinit var imageFilterService: ImageFilterService

    @InjectMockKs
    lateinit var contentService: ContentService

    private val testUserId = UUID.randomUUID()
    private val testSetId = UUID.randomUUID()

    private fun createTestUser(
        userId: UUID = testUserId,
        lastCreateDate: LocalDate? = null,
        dailyCreateCount: Int = 0,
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
        user.lastCreateDate = lastCreateDate
        user.dailyCreateCount = dailyCreateCount
        return user
    }

    private fun createTestContentSet(
        setId: UUID = testSetId,
        type: ContentType = ContentType.WORLDCUP,
        status: ContentStatus = ContentStatus.APPROVED,
        createdBy: UUID = testUserId,
        itemCount: Int = 16,
    ): ContentSet {
        val contentSet = ContentSet(
            type = type,
            title = "Test WorldCup",
            category = "entertainment",
            spiceLevel = SpiceLevel.MILD,
            language = "ko",
            status = status,
            createdBy = createdBy,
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

    private fun createWorldcupRequest(): CreateContentSetRequest {
        return CreateContentSetRequest(
            type = ContentType.WORLDCUP,
            title = "Best Food",
            category = "food",
            spiceLevel = SpiceLevel.MILD,
            language = "ko",
            items = (1..16).map { CreateItemRequest(text = "Food $it") },
        )
    }

    private fun createBalanceRequest(): CreateContentSetRequest {
        return CreateContentSetRequest(
            type = ContentType.BALANCE,
            title = "A vs B",
            category = "lifestyle",
            spiceLevel = SpiceLevel.MILD,
            language = "ko",
            items = listOf(
                CreateItemRequest(text = "Option A"),
                CreateItemRequest(text = "Option B"),
            ),
        )
    }

    @Test
    fun `월드컵 생성 성공 (16개)`() {
        // given
        val user = createTestUser()
        val request = createWorldcupRequest()

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentFilterService.validate(*anyVararg()) } just runs
        every { imageFilterService.validate(any()) } just runs
        every { contentSetRepository.save(any<ContentSet>()) } answers { firstArg() }

        // when
        val result = contentService.createContentSet(testUserId, request)

        // then
        assertNotNull(result)
        assertEquals(ContentType.WORLDCUP, result.type)
        assertEquals("Best Food", result.title)
        verify { contentSetRepository.save(any<ContentSet>()) }
    }

    @Test
    fun `밸런스 생성 성공 (2개)`() {
        // given
        val user = createTestUser()
        val request = createBalanceRequest()

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentFilterService.validate(*anyVararg()) } just runs
        every { imageFilterService.validate(any()) } just runs
        every { contentSetRepository.save(any<ContentSet>()) } answers { firstArg() }

        // when
        val result = contentService.createContentSet(testUserId, request)

        // then
        assertNotNull(result)
        assertEquals(ContentType.BALANCE, result.type)
        assertEquals(2, result.items.size)
    }

    @Test
    fun `아이템 수 불일치 - 월드컵`() {
        // given
        val user = createTestUser()
        val request = CreateContentSetRequest(
            type = ContentType.WORLDCUP,
            title = "Test",
            category = "test",
            spiceLevel = SpiceLevel.MILD,
            language = "ko",
            items = (1..8).map { CreateItemRequest(text = "Item $it") }, // 8 items, should be 16
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)

        // when & then
        val ex = assertThrows<BusinessException> {
            contentService.createContentSet(testUserId, request)
        }
        assertEquals(ErrorCode.INVALID_ITEM_COUNT, ex.errorCode)
    }

    @Test
    fun `아이템 수 불일치 - 밸런스`() {
        // given
        val user = createTestUser()
        val request = CreateContentSetRequest(
            type = ContentType.BALANCE,
            title = "Test",
            category = "test",
            spiceLevel = SpiceLevel.MILD,
            language = "ko",
            items = (1..5).map { CreateItemRequest(text = "Item $it") }, // 5 items, should be 2
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)

        // when & then
        val ex = assertThrows<BusinessException> {
            contentService.createContentSet(testUserId, request)
        }
        assertEquals(ErrorCode.INVALID_ITEM_COUNT, ex.errorCode)
    }

    @Test
    fun `하루 1회 초과`() {
        // given
        val todayUtc = LocalDate.now(ZoneOffset.UTC)
        val user = createTestUser(lastCreateDate = todayUtc, dailyCreateCount = 1)
        val request = createWorldcupRequest()

        every { userRepository.findById(testUserId) } returns Optional.of(user)

        // when & then
        val ex = assertThrows<BusinessException> {
            contentService.createContentSet(testUserId, request)
        }
        assertEquals(ErrorCode.DAILY_LIMIT_EXCEEDED, ex.errorCode)
    }

    @Test
    fun `UTC 리셋 후 재생성 가능`() {
        // given
        val yesterdayUtc = LocalDate.now(ZoneOffset.UTC).minusDays(1)
        val user = createTestUser(lastCreateDate = yesterdayUtc, dailyCreateCount = 1)
        val request = createWorldcupRequest()

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentFilterService.validate(*anyVararg()) } just runs
        every { imageFilterService.validate(any()) } just runs
        every { contentSetRepository.save(any<ContentSet>()) } answers { firstArg() }

        // when
        val result = contentService.createContentSet(testUserId, request)

        // then
        assertNotNull(result)
        assertEquals(1, user.dailyCreateCount)
    }

    @Test
    fun `금칙어 거부`() {
        // given
        val user = createTestUser()
        val request = createWorldcupRequest()

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentFilterService.validate(*anyVararg()) } throws
            BusinessException(ErrorCode.CONTENT_REJECTED)

        // when & then
        val ex = assertThrows<BusinessException> {
            contentService.createContentSet(testUserId, request)
        }
        assertEquals(ErrorCode.CONTENT_REJECTED, ex.errorCode)
    }

    @Test
    fun `콘텐츠 조회 - APPROVED 노출`() {
        // given
        val contentSet = createTestContentSet(status = ContentStatus.APPROVED)
        val otherUserId = UUID.randomUUID()

        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet

        // when
        val result = contentService.getContentSet(testSetId, otherUserId)

        // then
        assertNotNull(result)
        assertEquals(testSetId, result.setId)
    }

    @Test
    fun `콘텐츠 조회 - 자기 PENDING 조회 가능`() {
        // given
        val contentSet = createTestContentSet(status = ContentStatus.PENDING, createdBy = testUserId)

        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet

        // when
        val result = contentService.getContentSet(testSetId, testUserId)

        // then
        assertNotNull(result)
        assertEquals(ContentStatus.PENDING, result.status)
    }

    @Test
    fun `콘텐츠 조회 - 타인 PENDING 조회 불가`() {
        // given
        val contentSet = createTestContentSet(status = ContentStatus.PENDING, createdBy = testUserId)
        val otherUserId = UUID.randomUUID()

        every { contentSetRepository.findByIdWithItems(testSetId) } returns contentSet

        // when & then
        val ex = assertThrows<BusinessException> {
            contentService.getContentSet(testSetId, otherUserId)
        }
        assertEquals(ErrorCode.CONTENT_NOT_FOUND, ex.errorCode)
    }

    @Test
    fun `콘텐츠 삭제 - 본인만 가능`() {
        // given
        val contentSet = createTestContentSet(createdBy = testUserId)
        val otherUserId = UUID.randomUUID()

        every { contentSetRepository.findById(testSetId) } returns Optional.of(contentSet)

        // when & then
        val ex = assertThrows<BusinessException> {
            contentService.deleteContentSet(testSetId, otherUserId)
        }
        assertEquals(ErrorCode.FORBIDDEN, ex.errorCode)
    }
}
