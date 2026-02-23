package com.example.pickly.auth.controller

import com.example.pickly.auth.dto.AuthResponse
import com.example.pickly.auth.dto.AuthUserResponse
import com.example.pickly.auth.security.CurrentUserResolver
import com.example.pickly.auth.service.AuthService
import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import io.mockk.justRun
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.UUID

@WebMvcTest(AuthController::class)
@AutoConfigureMockMvc(addFilters = false)
@Import(CurrentUserResolver::class)
class AuthControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var authService: AuthService

    private val testUserId = UUID.randomUUID()

    private fun stubAuthResponse(isNewUser: Boolean = false) = AuthResponse(
        accessToken = "test-access-token",
        refreshToken = "test-refresh-token",
        user = AuthUserResponse(
            userId = testUserId,
            email = "test@gmail.com",
            nickname = "testuser",
            profileImageUrl = null,
            onboardingCompleted = false,
        ),
        isNewUser = isNewUser,
    )

    // --- POST /api/v1/auth/google ---

    @Test
    fun `POST google - 200 성공`() {
        every { authService.googleLogin("valid-id-token") } returns stubAuthResponse(isNewUser = true)

        mockMvc.perform(
            post("/api/v1/auth/google")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id_token": "valid-id-token"}"""),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.access_token").value("test-access-token"))
            .andExpect(jsonPath("$.data.refresh_token").value("test-refresh-token"))
            .andExpect(jsonPath("$.data.is_new_user").value(true))
            .andExpect(jsonPath("$.data.user.email").value("test@gmail.com"))
    }

    @Test
    fun `POST google - 400 잘못된 토큰`() {
        every { authService.googleLogin(any()) } throws BusinessException(ErrorCode.INVALID_TOKEN)

        mockMvc.perform(
            post("/api/v1/auth/google")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"id_token": "bad-token"}"""),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("AUTH_001"))
    }

    // --- POST /api/v1/auth/refresh ---

    @Test
    fun `POST refresh - 200 성공`() {
        every { authService.refresh("valid-refresh-token") } returns stubAuthResponse()

        mockMvc.perform(
            post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"refresh_token": "valid-refresh-token"}"""),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.access_token").value("test-access-token"))
            .andExpect(jsonPath("$.data.refresh_token").value("test-refresh-token"))
    }

    @Test
    fun `POST refresh - 401 유효하지 않은 토큰`() {
        every { authService.refresh(any()) } throws BusinessException(ErrorCode.UNAUTHORIZED)

        mockMvc.perform(
            post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"refresh_token": "expired-token"}"""),
        )
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("AUTH_002"))
    }

    // --- DELETE /api/v1/auth/logout ---

    @Test
    fun `DELETE logout - 204 성공`() {
        justRun { authService.logout("some-refresh-token") }

        mockMvc.perform(
            delete("/api/v1/auth/logout")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"refresh_token": "some-refresh-token"}"""),
        )
            .andExpect(status().isNoContent)
    }

    @Test
    fun `DELETE logout - 400 빈 토큰`() {
        // LogoutRequest의 refreshToken에 @NotBlank가 걸려 있으므로,
        // 빈 문자열 전송 시 MethodArgumentNotValidException → 400
        mockMvc.perform(
            delete("/api/v1/auth/logout")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"refresh_token": ""}"""),
        )
            .andExpect(status().isBadRequest)
    }
}
