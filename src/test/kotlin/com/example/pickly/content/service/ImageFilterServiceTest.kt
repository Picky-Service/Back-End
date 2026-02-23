package com.example.pickly.content.service

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class ImageFilterServiceTest {

    private lateinit var imageFilterService: ImageFilterService

    @BeforeEach
    fun setUp() {
        imageFilterService = ImageFilterService()
    }

    @Test
    fun `HTTPS 이미지 URL 통과`() {
        assertDoesNotThrow {
            imageFilterService.validate(listOf("https://example.com/image.jpg"))
        }
    }

    @Test
    fun `여러 이미지 URL 통과`() {
        assertDoesNotThrow {
            imageFilterService.validate(
                listOf(
                    "https://cdn.example.com/photo.png",
                    "https://images.example.com/pic.webp",
                    null,
                ),
            )
        }
    }

    @Test
    fun `null 및 빈 URL 무시`() {
        assertDoesNotThrow {
            imageFilterService.validate(listOf(null, null, ""))
        }
    }

    @Test
    fun `빈 리스트 통과`() {
        assertDoesNotThrow {
            imageFilterService.validate(emptyList())
        }
    }

    @Test
    fun `HTTP URL 거부`() {
        val ex = assertThrows<BusinessException> {
            imageFilterService.validate(listOf("http://example.com/image.jpg"))
        }
        assertEquals(ErrorCode.INVALID_IMAGE_URL, ex.errorCode)
    }

    @Test
    fun `잘못된 URL 형식 거부`() {
        val ex = assertThrows<BusinessException> {
            imageFilterService.validate(listOf("not a url at all"))
        }
        assertEquals(ErrorCode.INVALID_IMAGE_URL, ex.errorCode)
    }

    @Test
    fun `차단 도메인 거부`() {
        val ex = assertThrows<BusinessException> {
            imageFilterService.validate(listOf("https://pornhub.com/image.jpg"))
        }
        assertEquals(ErrorCode.CONTENT_REJECTED, ex.errorCode)
    }

    @Test
    fun `차단 도메인 서브도메인 거부`() {
        val ex = assertThrows<BusinessException> {
            imageFilterService.validate(listOf("https://cdn.xvideos.com/thumb.jpg"))
        }
        assertEquals(ErrorCode.CONTENT_REJECTED, ex.errorCode)
    }

    @Test
    fun `허용되지 않은 확장자 거부`() {
        val ex = assertThrows<BusinessException> {
            imageFilterService.validate(listOf("https://example.com/file.exe"))
        }
        assertEquals(ErrorCode.INVALID_IMAGE_URL, ex.errorCode)
    }

    @Test
    fun `허용 확장자 - jpg, png, gif, webp, svg`() {
        assertDoesNotThrow {
            imageFilterService.validate(
                listOf(
                    "https://example.com/a.jpg",
                    "https://example.com/b.jpeg",
                    "https://example.com/c.png",
                    "https://example.com/d.gif",
                    "https://example.com/e.webp",
                    "https://example.com/f.svg",
                ),
            )
        }
    }

    @Test
    fun `확장자 없는 CDN URL 통과`() {
        assertDoesNotThrow {
            imageFilterService.validate(listOf("https://cdn.cloudflare.com/images/abc123"))
        }
    }

    @Test
    fun `URL 길이 초과 거부`() {
        val longUrl = "https://example.com/" + "a".repeat(500)
        val ex = assertThrows<BusinessException> {
            imageFilterService.validate(listOf(longUrl))
        }
        assertEquals(ErrorCode.INVALID_IMAGE_URL, ex.errorCode)
    }
}
