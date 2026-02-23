package com.example.pickly.report.controller

import com.example.pickly.auth.security.CurrentUserResolver
import com.example.pickly.auth.security.UserPrincipal
import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.report.dto.ReportResponse
import com.example.pickly.report.service.ReportService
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.UUID

@WebMvcTest(ReportController::class)
@AutoConfigureMockMvc(addFilters = false)
@Import(CurrentUserResolver::class)
class ReportControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var reportService: ReportService

    private val testUserId = UUID.randomUUID()
    private val testSetId = UUID.randomUUID()

    private fun userAuth(userId: UUID = testUserId, role: String = "USER") = authentication(
        UsernamePasswordAuthenticationToken(
            UserPrincipal(userId, role),
            null,
            listOf(SimpleGrantedAuthority("ROLE_$role")),
        ),
    )

    private fun reportRequestBody() = """
        {
            "set_id": "$testSetId",
            "reason": "HATE",
            "description": "혐오 표현 포함"
        }
    """.trimIndent()

    // --- POST /api/v1/reports ---

    @Test
    fun `POST reports - 201 성공`() {
        val reportId = UUID.randomUUID()
        every { reportService.report(testUserId, any()) } returns ReportResponse(
            reportId = reportId,
            message = "신고가 접수되었습니다",
        )

        mockMvc.perform(
            post("/api/v1/reports")
                .with(userAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content(reportRequestBody()),
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.report_id").value(reportId.toString()))
            .andExpect(jsonPath("$.data.message").value("신고가 접수되었습니다"))
    }

    @Test
    fun `POST reports - 409 중복 신고`() {
        every { reportService.report(testUserId, any()) } throws
            BusinessException(ErrorCode.DUPLICATE_RESOURCE)

        mockMvc.perform(
            post("/api/v1/reports")
                .with(userAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content(reportRequestBody()),
        )
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("COMMON_003"))
    }

    @Test
    fun `POST reports - 401 미인증`() {
        mockMvc.perform(
            post("/api/v1/reports")
                .contentType(MediaType.APPLICATION_JSON)
                .content(reportRequestBody()),
        )
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("AUTH_002"))
    }
}
