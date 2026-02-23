package com.example.pickly.content.controller

import com.example.pickly.auth.security.CurrentUser
import com.example.pickly.common.response.ApiResponse
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.dto.MyContentResponse
import com.example.pickly.content.service.MyContentService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "내 콘텐츠 (My Content)", description = "내가 생성한 콘텐츠 목록 및 통계 API")
@RestController
@RequestMapping("/api/v1/sets")
class MyContentController(
    private val myContentService: MyContentService,
) {

    @Operation(
        summary = "내 콘텐츠 목록 조회",
        description = "현재 로그인한 사용자가 생성한 콘텐츠 목록을 페이징하여 조회합니다. 오늘의 생성 상태도 함께 반환됩니다.",
    )
    @SwaggerApiResponse(responseCode = "200", description = "내 콘텐츠 목록 조회 성공")
    @SwaggerApiResponse(responseCode = "401", description = "인증 필요")
    @GetMapping("/my")
    fun getMyContent(
        @CurrentUser userId: UUID,
        @Parameter(description = "콘텐츠 상태 필터 (PENDING, APPROVED, REJECTED)", example = "APPROVED")
        @RequestParam(required = false) status: ContentStatus?,
        @Parameter(description = "페이지 번호 (0부터 시작)", example = "0")
        @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "페이지 크기", example = "20")
        @RequestParam(defaultValue = "20") size: Int,
    ): ResponseEntity<ApiResponse<MyContentResponse>> {
        val response = myContentService.getMyContent(userId, status, page, size)
        return ResponseEntity.ok(ApiResponse.success(response))
    }
}
