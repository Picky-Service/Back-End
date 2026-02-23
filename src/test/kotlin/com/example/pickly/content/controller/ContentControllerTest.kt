package com.example.pickly.content.controller

import com.example.pickly.auth.security.CurrentUserResolver
import com.example.pickly.auth.security.UserPrincipal
import com.example.pickly.common.domain.SpiceLevel
import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.dto.ContentSetResponse
import com.example.pickly.content.dto.ItemResponse
import com.example.pickly.content.service.ContentService
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import io.mockk.justRun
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.LocalDateTime
import java.util.UUID

@WebMvcTest(ContentController::class)
@AutoConfigureMockMvc(addFilters = false)
@Import(CurrentUserResolver::class)
class ContentControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var contentService: ContentService

    private val testUserId = UUID.randomUUID()
    private val testSetId = UUID.randomUUID()

    private fun userAuth(userId: UUID = testUserId, role: String = "USER") = authentication(
        UsernamePasswordAuthenticationToken(
            UserPrincipal(userId, role),
            null,
            listOf(SimpleGrantedAuthority("ROLE_$role")),
        ),
    )

    private fun stubContentSetResponse() = ContentSetResponse(
        setId = testSetId,
        type = ContentType.BALANCE,
        title = "짜장면 vs 짬뽕",
        category = "음식",
        spiceLevel = SpiceLevel.MILD,
        language = "ko",
        status = ContentStatus.PENDING,
        createdBy = testUserId,
        items = listOf(
            ItemResponse(itemId = UUID.randomUUID(), text = "짜장면", imageUrl = null, position = 0),
            ItemResponse(itemId = UUID.randomUUID(), text = "짬뽕", imageUrl = null, position = 1),
        ),
        createdAt = LocalDateTime.of(2026, 2, 22, 12, 0),
    )

    // BALANCE 타입의 유효한 생성 요청 (items 2개)
    private val validCreateBody = """
        {
            "type": "BALANCE",
            "title": "짜장면 vs 짬뽕",
            "category": "음식",
            "spice_level": "MILD",
            "language": "ko",
            "items": [
                {"text": "짜장면"},
                {"text": "짬뽕"}
            ]
        }
    """.trimIndent()

    // --- POST /api/v1/sets ---

    @Test
    fun `POST sets - 201 성공`() {
        every { contentService.createContentSet(testUserId, any()) } returns stubContentSetResponse()

        mockMvc.perform(
            post("/api/v1/sets")
                .with(userAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content(validCreateBody),
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.title").value("짜장면 vs 짬뽕"))
            .andExpect(jsonPath("$.data.type").value("BALANCE"))
    }

    @Test
    fun `POST sets - 429 일일 제한`() {
        every { contentService.createContentSet(testUserId, any()) } throws
            BusinessException(ErrorCode.DAILY_LIMIT_EXCEEDED)

        mockMvc.perform(
            post("/api/v1/sets")
                .with(userAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content(validCreateBody),
        )
            .andExpect(status().isTooManyRequests)
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("CONTENT_004"))
    }

    @Test
    fun `POST sets - 400 유효성 실패`() {
        // title이 blank인 경우
        val invalidBody = """
            {
                "type": "BALANCE",
                "title": "",
                "category": "음식",
                "spice_level": "MILD",
                "language": "ko",
                "items": [
                    {"text": "짜장면"},
                    {"text": "짬뽕"}
                ]
            }
        """.trimIndent()

        mockMvc.perform(
            post("/api/v1/sets")
                .with(userAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidBody),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.success").value(false))
    }

    @Test
    fun `POST sets - 401 미인증`() {
        mockMvc.perform(
            post("/api/v1/sets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validCreateBody),
        )
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("AUTH_002"))
    }

    // --- GET /api/v1/sets/{id} ---

    @Test
    fun `GET sets id - 200 성공`() {
        // getContentSet은 @CurrentUser(required=false)이므로 userId는 null 가능
        every { contentService.getContentSet(testSetId, null) } returns stubContentSetResponse()

        mockMvc.perform(get("/api/v1/sets/$testSetId"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.set_id").value(testSetId.toString()))
    }

    @Test
    fun `GET sets id - 404 없음`() {
        val missingId = UUID.randomUUID()
        every { contentService.getContentSet(missingId, null) } throws
            BusinessException(ErrorCode.CONTENT_NOT_FOUND)

        mockMvc.perform(get("/api/v1/sets/$missingId"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("CONTENT_003"))
    }

    // --- DELETE /api/v1/sets/{id} ---

    @Test
    fun `DELETE sets id - 204 성공`() {
        justRun { contentService.deleteContentSet(testSetId, testUserId) }

        mockMvc.perform(
            delete("/api/v1/sets/$testSetId").with(userAuth()),
        )
            .andExpect(status().isNoContent)
    }

    @Test
    fun `DELETE sets id - 401 미인증`() {
        mockMvc.perform(delete("/api/v1/sets/$testSetId"))
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("AUTH_002"))
    }
}
