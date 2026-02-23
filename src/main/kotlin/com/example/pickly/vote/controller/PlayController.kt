package com.example.pickly.vote.controller

import com.example.pickly.auth.security.CurrentUser
import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.common.response.ApiResponse
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.vote.dto.BalancePlayResponse
import com.example.pickly.vote.dto.BracketResponse
import com.example.pickly.vote.dto.RankingPlayResponse
import com.example.pickly.vote.dto.WorldCupPlayResponse
import com.example.pickly.vote.service.PlayService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "플레이 (Play)", description = "플레이 세션 시작 및 월드컵 브래킷 조회 API")
@RestController
@RequestMapping("/api/v1/sets")
class PlayController(
    private val playService: PlayService,
    private val contentSetRepository: ContentSetRepository,
) {

    /**
     * 플레이 세션 시작 -- ContentType에 따라 WorldCup 또는 Balance 응답을 반환한다.
     * RANKING 타입은 Phase 2에서 지원 예정이므로 현재는 INVALID_INPUT 처리한다.
     */
    @Operation(
        summary = "플레이 세션 시작",
        description = "콘텐츠 타입에 따라 플레이 데이터를 반환합니다. WORLDCUP: 16강 토너먼트 매치업, BALANCE: A vs B 선택지. RANKING 타입은 Phase 2에서 지원 예정입니다.",
    )
    @SwaggerApiResponse(responseCode = "200", description = "플레이 세션 시작 성공")
    @SwaggerApiResponse(responseCode = "401", description = "인증 필요")
    @SwaggerApiResponse(responseCode = "404", description = "콘텐츠를 찾을 수 없음")
    @GetMapping("/{id}/play")
    fun play(
        @Parameter(description = "콘텐츠 세트 ID", required = true)
        @PathVariable id: UUID,
        @CurrentUser userId: UUID,
    ): ResponseEntity<ApiResponse<*>> {
        val contentSet = contentSetRepository.findById(id)
            .orElseThrow { BusinessException(ErrorCode.CONTENT_NOT_FOUND) }

        if (contentSet.status != ContentStatus.APPROVED) {
            throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)
        }

        return when (contentSet.type) {
            ContentType.WORLDCUP -> {
                val response: WorldCupPlayResponse = playService.getWorldCupPlay(id, userId)
                ResponseEntity.ok(ApiResponse.success(response))
            }
            ContentType.BALANCE -> {
                val response: BalancePlayResponse = playService.getBalancePlay(id, userId)
                ResponseEntity.ok(ApiResponse.success(response))
            }
            ContentType.RANKING -> {
                val response: RankingPlayResponse = playService.getRankingPlay(id, userId)
                ResponseEntity.ok(ApiResponse.success(response))
            }
        }
    }

    /** 월드컵 브래킷 조회 */
    @Operation(
        summary = "월드컵 브래킷 조회",
        description = "월드컵 콘텐츠의 현재 토너먼트 브래킷(대진표)을 조회합니다.",
    )
    @SwaggerApiResponse(responseCode = "200", description = "브래킷 조회 성공")
    @SwaggerApiResponse(responseCode = "401", description = "인증 필요")
    @SwaggerApiResponse(responseCode = "404", description = "콘텐츠를 찾을 수 없음")
    @GetMapping("/{id}/bracket")
    fun bracket(
        @Parameter(description = "콘텐츠 세트 ID", required = true)
        @PathVariable id: UUID,
        @CurrentUser userId: UUID,
    ): ResponseEntity<ApiResponse<BracketResponse>> {
        val response = playService.getBracket(id, userId)
        return ResponseEntity.ok(ApiResponse.success(response))
    }
}
