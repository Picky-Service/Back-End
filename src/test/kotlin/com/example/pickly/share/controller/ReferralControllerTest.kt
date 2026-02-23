package com.example.pickly.share.controller

import com.example.pickly.auth.security.CurrentUserResolver
import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.content.domain.ContentType
import com.example.pickly.share.dto.ReferralTrackResponse
import com.example.pickly.share.service.ShareService
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.UUID

@WebMvcTest(ReferralController::class)
@AutoConfigureMockMvc(addFilters = false)
@Import(CurrentUserResolver::class)
class ReferralControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var shareService: ShareService

    private val setId = UUID.randomUUID()

    private fun referralRequest(ref: String = "abc123xyz", channel: String? = "twitter") =
        """
        {
            "ref": "$ref",
            "channel": ${channel?.let { "\"$it\"" } ?: "null"}
        }
        """.trimIndent()

    @Test
    fun `POST referral track 성공`() {
        every { shareService.trackReferral(any(), any()) } returns ReferralTrackResponse(
            setId = setId,
            contentType = ContentType.BALANCE,
            shareCode = "abc123xyz",
            channel = "twitter",
        )

        mockMvc.perform(
            post("/api/v1/referral/track")
                .contentType(MediaType.APPLICATION_JSON)
                .content(referralRequest()),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.set_id").value(setId.toString()))
            .andExpect(jsonPath("$.data.share_code").value("abc123xyz"))
            .andExpect(jsonPath("$.data.content_type").value("BALANCE"))
            .andExpect(jsonPath("$.data.channel").value("twitter"))
    }

    @Test
    fun `POST referral track - 404 리퍼럴 없음`() {
        every { shareService.trackReferral(any(), any()) } throws BusinessException(ErrorCode.RESOURCE_NOT_FOUND)

        mockMvc.perform(
            post("/api/v1/referral/track")
                .contentType(MediaType.APPLICATION_JSON)
                .content(referralRequest(ref = "invalid")),
        )
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("COMMON_002"))
    }

    @Test
    fun `POST referral track - 400 검증 실패`() {
        mockMvc.perform(
            post("/api/v1/referral/track")
                .contentType(MediaType.APPLICATION_JSON)
                .content(referralRequest(ref = "")),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("COMMON_001"))
    }
}
