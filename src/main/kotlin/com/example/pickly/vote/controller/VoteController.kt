package com.example.pickly.vote.controller

import com.example.pickly.auth.security.CurrentUser
import com.example.pickly.common.response.ApiResponse
import com.example.pickly.vote.dto.RankingVoteRequest
import com.example.pickly.vote.dto.VoteRequest
import com.example.pickly.vote.dto.VoteResponse
import com.example.pickly.vote.service.VoteService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "투표 (Vote)", description = "투표 기록 API")
@RestController
@RequestMapping("/api/v1/votes")
class VoteController(
    private val voteService: VoteService,
) {

    @Operation(
        summary = "투표 기록",
        description = "월드컵 또는 밸런스 게임에서 선택한 아이템을 투표로 기록합니다. 실시간 집계 결과를 함께 반환합니다.",
    )
    @SwaggerApiResponse(responseCode = "201", description = "투표 기록 성공")
    @SwaggerApiResponse(responseCode = "400", description = "잘못된 요청 (유효성 검증 실패)")
    @SwaggerApiResponse(responseCode = "401", description = "인증 필요")
    @PostMapping
    fun vote(
        @CurrentUser userId: UUID,
        @Valid @RequestBody request: VoteRequest,
    ): ResponseEntity<ApiResponse<VoteResponse>> {
        val response = voteService.vote(userId, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response))
    }

    @Operation(
        summary = "랭킹 투표 기록",
        description = "랭킹 게임에서 사용자가 매긴 순위를 투표로 기록합니다. 모든 아이템의 순위를 제출해야 합니다.",
    )
    @SwaggerApiResponse(responseCode = "201", description = "랭킹 투표 기록 성공")
    @SwaggerApiResponse(responseCode = "400", description = "잘못된 요청 (유효성 검증 실패)")
    @SwaggerApiResponse(responseCode = "401", description = "인증 필요")
    @PostMapping("/ranking")
    fun rankingVote(
        @CurrentUser userId: UUID,
        @Valid @RequestBody request: RankingVoteRequest,
    ): ResponseEntity<ApiResponse<VoteResponse>> {
        val response = voteService.rankingVote(userId, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response))
    }
}
