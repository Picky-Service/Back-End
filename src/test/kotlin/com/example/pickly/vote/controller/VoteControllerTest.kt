package com.example.pickly.vote.controller

import com.example.pickly.auth.security.CurrentUserResolver
import com.example.pickly.auth.security.UserPrincipal
import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.content.domain.ContentType
import com.example.pickly.vote.dto.RealTimeResultResponse
import com.example.pickly.vote.dto.VoteItemResult
import com.example.pickly.vote.dto.VoteResponse
import com.example.pickly.vote.service.VoteService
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

@WebMvcTest(VoteController::class)
@AutoConfigureMockMvc(addFilters = false)
@Import(CurrentUserResolver::class)
class VoteControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var voteService: VoteService

    private val testUserId = UUID.randomUUID()
    private val testSetId = UUID.randomUUID()
    private val winnerItemId = UUID.randomUUID()
    private val loserItemId = UUID.randomUUID()

    private fun userAuth(userId: UUID = testUserId, role: String = "USER") = authentication(
        UsernamePasswordAuthenticationToken(
            UserPrincipal(userId, role),
            null,
            listOf(SimpleGrantedAuthority("ROLE_$role")),
        ),
    )

    private fun voteRequestBody() = """
        {
            "set_id": "$testSetId",
            "winner_item_id": "$winnerItemId",
            "loser_item_id": "$loserItemId"
        }
    """.trimIndent()

    private fun stubVoteResponse() = VoteResponse(
        voteId = UUID.randomUUID(),
        realTimeResult = RealTimeResultResponse(
            setId = testSetId,
            type = ContentType.BALANCE,
            items = listOf(
                VoteItemResult(itemId = winnerItemId, text = "짜장면", voteCount = 10, percentage = 60.0),
                VoteItemResult(itemId = loserItemId, text = "짬뽕", voteCount = 7, percentage = 40.0),
            ),
            totalVotes = 17,
            myChoice = winnerItemId,
        ),
    )

    // --- POST /api/v1/votes ---

    @Test
    fun `POST votes - 201 성공`() {
        every { voteService.vote(testUserId, any()) } returns stubVoteResponse()

        mockMvc.perform(
            post("/api/v1/votes")
                .with(userAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content(voteRequestBody()),
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.vote_id").exists())
            .andExpect(jsonPath("$.data.real_time_result.total_votes").value(17))
    }

    @Test
    fun `POST votes - 409 중복 투표`() {
        every { voteService.vote(testUserId, any()) } throws BusinessException(ErrorCode.ALREADY_VOTED)

        mockMvc.perform(
            post("/api/v1/votes")
                .with(userAuth())
                .contentType(MediaType.APPLICATION_JSON)
                .content(voteRequestBody()),
        )
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("VOTE_001"))
    }

    @Test
    fun `POST votes - 401 미인증`() {
        mockMvc.perform(
            post("/api/v1/votes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(voteRequestBody()),
        )
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("AUTH_002"))
    }
}
