package com.example.pickly.feed.controller

import com.example.pickly.auth.security.CurrentUserResolver
import com.example.pickly.auth.security.UserPrincipal
import com.example.pickly.content.domain.ContentType
import com.example.pickly.feed.domain.FeedSectionType
import com.example.pickly.feed.dto.FeedItemResponse
import com.example.pickly.feed.dto.FeedResponse
import com.example.pickly.feed.dto.FeedSectionResponse
import com.example.pickly.feed.service.FeedService
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.util.UUID

@WebMvcTest(FeedController::class)
@AutoConfigureMockMvc(addFilters = false)
@Import(CurrentUserResolver::class)
class FeedControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockkBean
    lateinit var feedService: FeedService

    private val testUserId = UUID.randomUUID()

    private fun userAuth(userId: UUID = testUserId, role: String = "USER") = authentication(
        UsernamePasswordAuthenticationToken(
            UserPrincipal(userId, role),
            null,
            listOf(SimpleGrantedAuthority("ROLE_$role")),
        ),
    )

    private fun stubFeedResponse() = FeedResponse(
        sections = listOf(
            FeedSectionResponse(
                sectionType = FeedSectionType.HOT_DEBATES,
                title = "핫한 논쟁",
                items = listOf(
                    FeedItemResponse(
                        setId = UUID.randomUUID(),
                        type = ContentType.BALANCE,
                        title = "짜장면 vs 짬뽕",
                        category = "음식",
                        thumbnailUrl = null,
                        participantsCount = 100,
                        controversyScore = 0.95,
                    ),
                ),
            ),
        ),
    )

    // --- GET /api/v1/feed ---

    @Test
    fun `GET feed - 200 인증O`() {
        every { feedService.getFeed(testUserId) } returns stubFeedResponse()

        mockMvc.perform(get("/api/v1/feed").with(userAuth()))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.sections").isArray)
            .andExpect(jsonPath("$.data.sections[0].title").value("핫한 논쟁"))
    }

    @Test
    fun `GET feed - 200 인증X`() {
        // @CurrentUser(required=false) → userId가 null로 전달
        every { feedService.getFeed(null) } returns stubFeedResponse()

        mockMvc.perform(get("/api/v1/feed"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.sections").isArray)
    }
}
