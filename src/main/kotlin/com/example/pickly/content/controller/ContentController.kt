package com.example.pickly.content.controller

import com.example.pickly.auth.security.CurrentUser
import com.example.pickly.common.response.ApiResponse
import com.example.pickly.content.dto.ContentSetResponse
import com.example.pickly.content.dto.CreateContentSetRequest
import com.example.pickly.content.service.ContentService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "콘텐츠 (Content)", description = "콘텐츠 세트 생성, 조회, 삭제 API")
@RestController
@RequestMapping("/api/v1/sets")
class ContentController(
    private val contentService: ContentService,
) {

    @Operation(
        summary = "콘텐츠 생성",
        description = "새로운 콘텐츠 세트를 생성합니다. 하루 1회 제한이 적용됩니다.",
    )
    @SwaggerApiResponse(responseCode = "201", description = "콘텐츠 생성 성공")
    @SwaggerApiResponse(responseCode = "400", description = "유효성 검사 실패")
    @SwaggerApiResponse(responseCode = "401", description = "인증 필요")
    @SwaggerApiResponse(responseCode = "429", description = "일일 생성 제한 초과")
    @PostMapping
    fun createContentSet(
        @CurrentUser userId: UUID,
        @Valid @RequestBody request: CreateContentSetRequest,
    ): ResponseEntity<ApiResponse<ContentSetResponse>> {
        val response = contentService.createContentSet(userId, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response))
    }

    @Operation(
        summary = "콘텐츠 상세 조회",
        description = "콘텐츠 세트의 상세 정보를 조회합니다. 인증 없이도 조회 가능합니다.",
    )
    @SwaggerApiResponse(responseCode = "200", description = "콘텐츠 조회 성공")
    @SwaggerApiResponse(responseCode = "404", description = "콘텐츠를 찾을 수 없음")
    @GetMapping("/{id}")
    fun getContentSet(
        @Parameter(description = "콘텐츠 세트 ID", required = true)
        @PathVariable id: UUID,
        @CurrentUser(required = false) userId: UUID?,
    ): ResponseEntity<ApiResponse<ContentSetResponse>> {
        val response = contentService.getContentSet(id, userId)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @Operation(
        summary = "콘텐츠 삭제",
        description = "본인이 생성한 콘텐츠 세트를 삭제합니다.",
    )
    @SwaggerApiResponse(responseCode = "204", description = "콘텐츠 삭제 성공")
    @SwaggerApiResponse(responseCode = "401", description = "인증 필요")
    @SwaggerApiResponse(responseCode = "403", description = "권한 없음 (본인 콘텐츠가 아님)")
    @SwaggerApiResponse(responseCode = "404", description = "콘텐츠를 찾을 수 없음")
    @DeleteMapping("/{id}")
    fun deleteContentSet(
        @Parameter(description = "콘텐츠 세트 ID", required = true)
        @PathVariable id: UUID,
        @CurrentUser userId: UUID,
    ): ResponseEntity<Void> {
        contentService.deleteContentSet(id, userId)
        return ResponseEntity.noContent().build()
    }
}
