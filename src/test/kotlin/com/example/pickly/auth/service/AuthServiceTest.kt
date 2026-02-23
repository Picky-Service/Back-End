package com.example.pickly.auth.service

import com.example.pickly.auth.infrastructure.GoogleTokenVerifier
import com.example.pickly.auth.infrastructure.GoogleUserInfo
import com.example.pickly.auth.infrastructure.JwtTokenProvider
import com.example.pickly.auth.infrastructure.RefreshTokenService
import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.user.domain.User
import com.example.pickly.user.domain.UserRole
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
import java.util.Optional
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@ExtendWith(MockKExtension::class)
class AuthServiceTest {

    @MockK
    lateinit var googleTokenVerifier: GoogleTokenVerifier

    @MockK
    lateinit var jwtTokenProvider: JwtTokenProvider

    @MockK
    lateinit var refreshTokenService: RefreshTokenService

    @MockK
    lateinit var userRepository: UserRepository

    @InjectMockKs
    lateinit var authService: AuthService

    private val testUserId = UUID.randomUUID()
    private val googleUserInfo = GoogleUserInfo(
        sub = "google-sub-123",
        email = "test@test.com",
        name = "Test User",
        picture = "https://example.com/photo.jpg",
    )

    private fun createTestUser(
        userId: UUID = testUserId,
        banned: Boolean = false,
    ): User {
        val user = User(
            provider = "google",
            providerId = "google-sub-123",
            email = "test@test.com",
            nickname = "Test User",
            profileImageUrl = "https://example.com/photo.jpg",
        )
        val field = User::class.java.getDeclaredField("userId")
        field.isAccessible = true
        field.set(user, userId)
        user.banned = banned
        return user
    }

    @Test
    fun `신규 Google 로그인 성공`() {
        // given
        val idToken = "valid-google-id-token"
        val savedUser = createTestUser()

        every { googleTokenVerifier.verify(idToken) } returns googleUserInfo
        every { userRepository.findByProviderAndProviderId("google", "google-sub-123") } returns null
        every { userRepository.save(any<User>()) } returns savedUser
        every { jwtTokenProvider.generateAccessToken(testUserId, "USER") } returns "access-token"
        every { refreshTokenService.generate() } returns "refresh-token"
        every { refreshTokenService.save("refresh-token", testUserId) } just runs

        // when
        val result = authService.googleLogin(idToken)

        // then
        assertTrue(result.isNewUser)
        assertEquals("access-token", result.accessToken)
        assertEquals("refresh-token", result.refreshToken)
        assertEquals(testUserId, result.user.userId)
        assertEquals("test@test.com", result.user.email)

        verify { userRepository.save(any<User>()) }
        verify { refreshTokenService.save("refresh-token", testUserId) }
    }

    @Test
    fun `기존 Google 로그인 성공`() {
        // given
        val idToken = "valid-google-id-token"
        val existingUser = createTestUser()

        every { googleTokenVerifier.verify(idToken) } returns googleUserInfo
        every { userRepository.findByProviderAndProviderId("google", "google-sub-123") } returns existingUser
        every { jwtTokenProvider.generateAccessToken(testUserId, "USER") } returns "access-token"
        every { refreshTokenService.generate() } returns "refresh-token"
        every { refreshTokenService.save("refresh-token", testUserId) } just runs

        // when
        val result = authService.googleLogin(idToken)

        // then
        assertFalse(result.isNewUser)
        assertEquals("access-token", result.accessToken)
        assertEquals(testUserId, result.user.userId)

        verify(exactly = 0) { userRepository.save(any<User>()) }
    }

    @Test
    fun `잘못된 idToken`() {
        // given
        val idToken = "invalid-token"

        every { googleTokenVerifier.verify(idToken) } throws
            BusinessException(ErrorCode.INVALID_TOKEN, "유효하지 않은 Google 토큰입니다")

        // when & then
        val ex = assertThrows<BusinessException> {
            authService.googleLogin(idToken)
        }
        assertEquals(ErrorCode.INVALID_TOKEN, ex.errorCode)
    }

    @Test
    fun `Refresh Token Rotation 성공`() {
        // given
        val oldRefreshToken = "old-refresh-token"
        val user = createTestUser()

        every { refreshTokenService.getUserId(oldRefreshToken) } returns testUserId
        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { refreshTokenService.rotate(oldRefreshToken, testUserId) } returns "new-refresh-token"
        every { jwtTokenProvider.generateAccessToken(testUserId, "USER") } returns "new-access-token"

        // when
        val result = authService.refresh(oldRefreshToken)

        // then
        assertFalse(result.isNewUser)
        assertEquals("new-access-token", result.accessToken)
        assertEquals("new-refresh-token", result.refreshToken)

        verify { refreshTokenService.rotate(oldRefreshToken, testUserId) }
    }

    @Test
    fun `유효하지 않은 Refresh Token`() {
        // given
        val refreshToken = "invalid-refresh-token"

        every { refreshTokenService.getUserId(refreshToken) } returns null

        // when & then
        val ex = assertThrows<BusinessException> {
            authService.refresh(refreshToken)
        }
        assertEquals(ErrorCode.UNAUTHORIZED, ex.errorCode)
    }

    @Test
    fun `로그아웃`() {
        // given
        val refreshToken = "refresh-token-to-delete"

        every { refreshTokenService.delete(refreshToken) } just runs

        // when
        authService.logout(refreshToken)

        // then
        verify { refreshTokenService.delete(refreshToken) }
    }
}
