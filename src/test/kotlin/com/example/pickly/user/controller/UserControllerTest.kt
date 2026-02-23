package com.example.pickly.user.controller

import com.example.pickly.auth.security.CurrentUserResolver
import com.example.pickly.auth.security.UserPrincipal
import com.example.pickly.common.domain.SpiceLevel
import com.example.pickly.user.domain.Gender
import com.example.pickly.user.dto.UserProfileResponse
import com.example.pickly.user.service.UserService
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Instant
import java.util.UUID

@WebMvcTest(UserController::class)
@AutoConfigureMockMvc(addFilters = false)
@Import(CurrentUserResolver::class)
class UserControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var userService: UserService

    private val testUserId = UUID.randomUUID()

    private fun userAuth(userId: UUID = testUserId, role: String = "USER") = authentication(
        UsernamePasswordAuthenticationToken(
            UserPrincipal(userId, role),
            null,
            listOf(SimpleGrantedAuthority("ROLE_$role")),
        ),
    )

    private fun stubProfile(userId: UUID = testUserId) = UserProfileResponse(
        userId = userId,
        email = "test@gmail.com",
        nickname = "testuser",
        profileImageUrl = null,
        language = "ko",
        country = "KR",
        birthYear = 1998,
        gender = Gender.MALE,
        interests = listOf("음식", "영화"),
        spiceLevel = SpiceLevel.MILD,
        onboardingCompleted = true,
        streakCount = 3,
        dailyCreateRemaining = 1,
        nextCreateResetTime = Instant.parse("2026-02-23T00:00:00Z"),
    )

    // --- GET /api/v1/users/me ---

    @Test
    fun `GET me - 200 인증O`() {
        every { userService.getMyProfile(testUserId) } returns stubProfile()

        mockMvc.perform(get("/api/v1/users/me").with(userAuth()))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.email").value("test@gmail.com"))
            .andExpect(jsonPath("$.data.nickname").value("testuser"))
            .andExpect(jsonPath("$.data.streak_count").value(3))
    }

    @Test
    fun `GET me - 401 미인증`() {
        // @CurrentUser(required=true) → CurrentUserResolver가 UNAUTHORIZED 예외를 던진다
        mockMvc.perform(get("/api/v1/users/me"))
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("AUTH_002"))
    }

    // --- PATCH /api/v1/users/me ---

    @Test
    fun `PATCH me - 200 성공`() {
        every { userService.updateMyProfile(testUserId, any()) } returns stubProfile()

        mockMvc.perform(
            patch("/api/v1/users/me")
                .with(userAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"nickname": "newnick", "language": "en"}"""),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.user_id").exists())
    }

    @Test
    fun `PATCH me - 400 유효성 실패`() {
        // nickname은 @Size(min=2, max=20) — 1자리 닉네임은 유효성 검사 실패
        mockMvc.perform(
            patch("/api/v1/users/me")
                .with(userAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"nickname": "a"}"""),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.success").value(false))
    }
}
