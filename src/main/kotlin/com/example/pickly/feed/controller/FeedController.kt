package com.example.pickly.feed.controller

import com.example.pickly.auth.security.CurrentUser
import com.example.pickly.common.response.ApiResponse
import com.example.pickly.feed.dto.FeedResponse
import com.example.pickly.feed.service.FeedService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "피드 (Feed)", description = "홈 피드 조회 API")
@RestController
@RequestMapping("/api/v1/feed")
class FeedController(
    private val feedService: FeedService,
) {

    @Operation(
        summary = "홈 피드 조회",
        description = "홈 화면 피드를 조회합니다. 인증 시 사용자 관심사 기반으로 개인화된 피드를 제공하며, 비인증 시에도 기본 피드를 반환합니다.",
    )
    @SwaggerApiResponse(responseCode = "200", description = "피드 조회 성공")
    @GetMapping
    fun getFeed(
        @CurrentUser(required = false) userId: UUID?,
    ): ResponseEntity<ApiResponse<FeedResponse>> {
        val response = feedService.getFeed(userId)
        return ResponseEntity.ok(ApiResponse.success(response))
    }
}
