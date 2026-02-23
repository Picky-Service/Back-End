package com.example.pickly.user.service

import com.example.pickly.common.domain.SpiceLevel
import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.user.domain.User
import com.example.pickly.user.dto.UpdateProfileRequest
import com.example.pickly.user.repository.UserRepository
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import tools.jackson.databind.ObjectMapper
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Optional
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@ExtendWith(MockKExtension::class)
class UserServiceTest {

    @MockK
    lateinit var userRepository: UserRepository

    @MockK
    lateinit var objectMapper: ObjectMapper

    @InjectMockKs
    lateinit var userService: UserService

    private val testUserId = UUID.randomUUID()

    private fun createTestUser(
        userId: UUID = testUserId,
        lastCreateDate: LocalDate? = null,
        lastActiveDate: LocalDate? = null,
        streakCount: Int = 0,
        interests: String? = null,
        spiceLevel: SpiceLevel? = null,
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
        user.lastActiveDate = lastActiveDate
        user.streakCount = streakCount
        user.interests = interests
        user.spiceLevel = spiceLevel
        return user
    }

    @Test
    fun `프로필 조회 성공`() {
        // given
        val todayUtc = LocalDate.now(ZoneOffset.UTC)
        val user = createTestUser(
            lastActiveDate = todayUtc,
            streakCount = 5,
            lastCreateDate = todayUtc.minusDays(1),
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)

        // when
        val result = userService.getMyProfile(testUserId)

        // then
        assertNotNull(result)
        assertEquals(testUserId, result.userId)
        assertEquals("test@test.com", result.email)
        assertEquals(5, result.streakCount)
        assertEquals(1, result.dailyCreateRemaining) // lastCreateDate != today
    }

    @Test
    fun `프로필 조회 - daily_create_remaining 0 (오늘 생성)`() {
        // given
        val todayUtc = LocalDate.now(ZoneOffset.UTC)
        val user = createTestUser(lastCreateDate = todayUtc)

        every { userRepository.findById(testUserId) } returns Optional.of(user)

        // when
        val result = userService.getMyProfile(testUserId)

        // then
        assertEquals(0, result.dailyCreateRemaining)
    }

    @Test
    fun `프로필 조회 - daily_create_remaining 1 (생성 안함)`() {
        // given
        val user = createTestUser(lastCreateDate = null)

        every { userRepository.findById(testUserId) } returns Optional.of(user)

        // when
        val result = userService.getMyProfile(testUserId)

        // then
        assertEquals(1, result.dailyCreateRemaining)
    }

    @Test
    fun `부분 업데이트 - nickname만 변경`() {
        // given
        val user = createTestUser()
        val request = UpdateProfileRequest(nickname = "new-nick")

        every { userRepository.findById(testUserId) } returns Optional.of(user)

        // when
        val result = userService.updateMyProfile(testUserId, request)

        // then
        assertEquals("new-nick", result.nickname)
        assertEquals("test@test.com", result.email) // email unchanged
    }

    @Test
    fun `온보딩 완료 판정 - interests와 spiceLevel 모두 설정`() {
        // given
        val user = createTestUser()
        val request = UpdateProfileRequest(
            interests = listOf("music", "sports"),
            spiceLevel = SpiceLevel.MEDIUM,
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { objectMapper.writeValueAsString(listOf("music", "sports")) } returns """["music","sports"]"""

        // when
        val result = userService.updateMyProfile(testUserId, request)

        // then
        assertTrue(result.onboardingCompleted)
    }

    @Test
    fun `온보딩 미완료 - interests만 설정하고 spiceLevel 미설정`() {
        // given
        val user = createTestUser()
        val request = UpdateProfileRequest(
            interests = listOf("music"),
        )

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { objectMapper.writeValueAsString(listOf("music")) } returns """["music"]"""

        // when
        val result = userService.updateMyProfile(testUserId, request)

        // then
        // spiceLevel is null, so onboardingCompleted remains false
        assertEquals(false, result.onboardingCompleted)
    }

    @Test
    fun `사용자 없음`() {
        // given
        every { userRepository.findById(testUserId) } returns Optional.empty()

        // when & then
        val ex = assertThrows<BusinessException> {
            userService.getMyProfile(testUserId)
        }
        assertEquals(ErrorCode.USER_NOT_FOUND, ex.errorCode)
    }
}
