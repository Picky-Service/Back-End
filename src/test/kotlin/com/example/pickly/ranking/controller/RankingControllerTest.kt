package com.example.pickly.ranking.controller

import com.example.pickly.auth.security.CurrentUserResolver
import com.example.pickly.content.domain.ContentType
import com.example.pickly.ranking.dto.RankingItemResponse
import com.example.pickly.ranking.dto.RankingResponse
import com.example.pickly.ranking.service.RankingService
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.UUID

@WebMvcTest(RankingController::class)
@AutoConfigureMockMvc(addFilters = false)
@Import(CurrentUserResolver::class)
class RankingControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var rankingService: RankingService

    private fun stubRankingResponse(period: String = "all", sort: String = "popular") = RankingResponse(
        period = period,
        sortBy = sort,
        items = listOf(
            RankingItemResponse(
                rank = 1,
                setId = UUID.randomUUID(),
                title = "짜장면 vs 짬뽕",
                type = ContentType.BALANCE,
                score = 150.0,
                participants = 150,
                controversyScore = 0.95,
                thumbnailUrl = null,
            ),
        ),
        page = 0,
        totalPages = 1,
    )

    // --- GET /api/v1/rankings ---

    @Test
    fun `GET rankings - 200 기본`() {
        // 기본 파라미터: period=all, sort=popular, page=0, size=20
        every {
            rankingService.getRankings("all", "popular", null, null, 0, 20)
        } returns stubRankingResponse()

        mockMvc.perform(get("/api/v1/rankings"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.period").value("all"))
            .andExpect(jsonPath("$.data.items").isArray)
            .andExpect(jsonPath("$.data.items[0].rank").value(1))
    }

    @Test
    fun `GET rankings - 200 필터 조합`() {
        every {
            rankingService.getRankings("24h", "popular", "음식", null, 0, 20)
        } returns stubRankingResponse(period = "24h")

        mockMvc.perform(
            get("/api/v1/rankings")
                .param("period", "24h")
                .param("category", "음식"),
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.period").value("24h"))
    }
}
