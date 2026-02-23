package com.example.pickly.admin.controller

import com.example.pickly.admin.dto.AddBannedWordRequest
import com.example.pickly.admin.dto.BannedWordResponse
import com.example.pickly.admin.dto.RejectRequest
import com.example.pickly.admin.service.AdminContentService
import com.example.pickly.common.response.ApiResponse
import com.example.pickly.common.response.PageResponse
import com.example.pickly.content.dto.ContentSetResponse
import com.example.pickly.content.service.ContentFilterService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "운영자 - 콘텐츠 (Admin Content)", description = "운영자 전용 콘텐츠 모더레이션 및 금칙어 관리 API")
@RestController
@RequestMapping("/api/v1/admin")
class AdminContentController(
    private val adminContentService: AdminContentService,
    private val contentFilterService: ContentFilterService,
) {

    // --- 콘텐츠 모더레이션 ---

    @Operation(summary = "승인 대기열 조회", description = "승인 대기 상태(PENDING)인 콘텐츠 세트 목록을 페이지네이션으로 조회합니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "200", description = "조회 성공"),
        SwaggerApiResponse(responseCode = "403", description = "ADMIN 권한 필요"),
    )
    @GetMapping("/sets/pending")
    fun getPendingSets(
        @Parameter(description = "페이지 번호 (0-based)", example = "0")
        @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "페이지 크기", example = "20")
        @RequestParam(defaultValue = "20") size: Int,
    ): ResponseEntity<ApiResponse<PageResponse<ContentSetResponse>>> {
        val response = adminContentService.getPendingSets(page, size)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @Operation(summary = "콘텐츠 승인", description = "대기 중인 콘텐츠 세트를 승인합니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "200", description = "승인 성공"),
        SwaggerApiResponse(responseCode = "403", description = "ADMIN 권한 필요"),
        SwaggerApiResponse(responseCode = "404", description = "콘텐츠를 찾을 수 없음"),
    )
    @PatchMapping("/sets/{id}/approve")
    fun approveSet(
        @Parameter(description = "콘텐츠 세트 ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @PathVariable id: UUID,
    ): ResponseEntity<ApiResponse<Unit>> {
        adminContentService.approveSet(id)
        return ResponseEntity.ok(ApiResponse.success(Unit))
    }

    @Operation(summary = "콘텐츠 반려", description = "대기 중인 콘텐츠 세트를 사유와 함께 반려합니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "200", description = "반려 성공"),
        SwaggerApiResponse(responseCode = "403", description = "ADMIN 권한 필요"),
        SwaggerApiResponse(responseCode = "404", description = "콘텐츠를 찾을 수 없음"),
    )
    @PatchMapping("/sets/{id}/reject")
    fun rejectSet(
        @Parameter(description = "콘텐츠 세트 ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @PathVariable id: UUID,
        @RequestBody request: RejectRequest,
    ): ResponseEntity<ApiResponse<Unit>> {
        adminContentService.rejectSet(id, request.reason)
        return ResponseEntity.ok(ApiResponse.success(Unit))
    }

    @Operation(summary = "콘텐츠 삭제", description = "콘텐츠 세트를 영구 삭제합니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "204", description = "삭제 성공"),
        SwaggerApiResponse(responseCode = "403", description = "ADMIN 권한 필요"),
        SwaggerApiResponse(responseCode = "404", description = "콘텐츠를 찾을 수 없음"),
    )
    @DeleteMapping("/sets/{id}")
    fun deleteSet(
        @Parameter(description = "콘텐츠 세트 ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @PathVariable id: UUID,
    ): ResponseEntity<Void> {
        adminContentService.deleteSet(id)
        return ResponseEntity.noContent().build()
    }

    // --- 금칙어 필터 관리 ---

    @Operation(summary = "금칙어 목록 조회", description = "등록된 모든 금칙어 목록을 조회합니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "200", description = "조회 성공"),
        SwaggerApiResponse(responseCode = "403", description = "ADMIN 권한 필요"),
    )
    @GetMapping("/filters")
    fun getBannedWords(): ResponseEntity<ApiResponse<BannedWordResponse>> {
        val words = contentFilterService.getBannedWords().toList()
        return ResponseEntity.ok(ApiResponse.success(BannedWordResponse(words)))
    }

    @Operation(summary = "금칙어 추가", description = "새로운 금칙어를 등록합니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "200", description = "추가 성공"),
        SwaggerApiResponse(responseCode = "403", description = "ADMIN 권한 필요"),
    )
    @PostMapping("/filters")
    fun addBannedWord(
        @Valid @RequestBody request: AddBannedWordRequest,
    ): ResponseEntity<ApiResponse<BannedWordResponse>> {
        contentFilterService.addBannedWord(request.word)
        val words = contentFilterService.getBannedWords().toList()
        return ResponseEntity.ok(ApiResponse.success(BannedWordResponse(words)))
    }

    @Operation(summary = "금칙어 삭제", description = "등록된 금칙어를 삭제합니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "200", description = "삭제 성공"),
        SwaggerApiResponse(responseCode = "403", description = "ADMIN 권한 필요"),
    )
    @DeleteMapping("/filters/{word}")
    fun removeBannedWord(
        @Parameter(description = "삭제할 금칙어", example = "욕설")
        @PathVariable word: String,
    ): ResponseEntity<ApiResponse<BannedWordResponse>> {
        contentFilterService.removeBannedWord(word)
        val words = contentFilterService.getBannedWords().toList()
        return ResponseEntity.ok(ApiResponse.success(BannedWordResponse(words)))
    }
}
