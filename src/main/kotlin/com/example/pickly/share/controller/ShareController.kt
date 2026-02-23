package com.example.pickly.share.controller

import com.example.pickly.auth.security.CurrentUser
import com.example.pickly.common.response.ApiResponse
import com.example.pickly.share.dto.ShareCardResponse
import com.example.pickly.share.service.OgImageService
import com.example.pickly.share.service.ShareService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.CacheControl
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import java.util.concurrent.TimeUnit

@Tag(name = "공유 (Share)", description = "콘텐츠 공유 카드 생성 API")
@RestController
@RequestMapping("/api/v1/share")
class ShareController(
    private val shareService: ShareService,
    private val ogImageService: OgImageService,
) {

    @Operation(
        summary = "공유 카드 생성",
        description = "콘텐츠의 공유 카드 데이터를 생성합니다. 딥링크, OG 메타 태그, 콘텐츠 요약 정보를 반환합니다. 인증 없이도 사용 가능합니다.",
    )
    @SwaggerApiResponse(responseCode = "200", description = "공유 카드 생성 성공")
    @SwaggerApiResponse(responseCode = "404", description = "콘텐츠를 찾을 수 없음")
    @GetMapping("/{setId}/card")
    fun getShareCard(
        @Parameter(description = "콘텐츠 세트 ID", required = true)
        @PathVariable setId: UUID,
        @CurrentUser(required = false) userId: UUID?,
    ): ResponseEntity<ApiResponse<ShareCardResponse>> {
        val response = shareService.getShareCard(setId, userId)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @Operation(
        summary = "OG 이미지 조회",
        description = "콘텐츠의 OG 이미지를 PNG 형식으로 반환합니다. 1시간 캐시됩니다.",
    )
    @SwaggerApiResponse(responseCode = "200", description = "OG 이미지 반환")
    @SwaggerApiResponse(responseCode = "404", description = "콘텐츠를 찾을 수 없음")
    @GetMapping("/{setId}/og-image", produces = [MediaType.IMAGE_PNG_VALUE])
    fun getOgImage(
        @Parameter(description = "콘텐츠 세트 ID", required = true)
        @PathVariable setId: UUID,
    ): ResponseEntity<ByteArray> {
        val image = ogImageService.generateOgImage(setId)
        return ResponseEntity.ok()
            .cacheControl(CacheControl.maxAge(1, TimeUnit.HOURS))
            .contentType(MediaType.IMAGE_PNG)
            .body(image)
    }
}
