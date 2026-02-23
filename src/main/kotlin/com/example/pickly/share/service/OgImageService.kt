package com.example.pickly.share.service

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.common.service.MessageService
import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.infrastructure.redis.RedisService
import org.springframework.stereotype.Service
import java.awt.Color
import java.awt.Font
import java.awt.GradientPaint
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.util.UUID
import javax.imageio.ImageIO

@Service
class OgImageService(
    private val contentSetRepository: ContentSetRepository,
    private val redisService: RedisService,
    private val messageService: MessageService,
) {

    companion object {
        private const val WIDTH = 1200
        private const val HEIGHT = 630
        private const val MAX_TITLE_LENGTH = 30
    }

    fun generateOgImage(setId: UUID): ByteArray {
        val cached = redisService.getOgImageCache(setId)
        if (cached != null) return cached

        val contentSet = contentSetRepository.findByIdWithItems(setId)
            ?: throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)

        val image = renderOgImage(contentSet)

        try {
            redisService.setOgImageCache(setId, image)
        } catch (_: Exception) {
            // Cache failure is non-critical
        }

        return image
    }

    private fun renderOgImage(contentSet: ContentSet): ByteArray {
        val image = BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB)
        val g2d = image.createGraphics()

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)

        // 보라색 그라데이션 배경 (#6C5CE7 → #A29BFE)
        val gradient = GradientPaint(
            0f, 0f, Color(0x6C, 0x5C, 0xE7),
            WIDTH.toFloat(), HEIGHT.toFloat(), Color(0xA2, 0x9B, 0xFE),
        )
        g2d.paint = gradient
        g2d.fillRect(0, 0, WIDTH, HEIGHT)

        // 타입 배지
        val typeBadge = messageService.get("content_type.${contentSet.type.name}")
        g2d.font = Font(Font.SANS_SERIF, Font.BOLD, 28)
        g2d.color = Color(255, 255, 255, 200)
        val badgeMetrics = g2d.fontMetrics
        val badgeWidth = badgeMetrics.stringWidth(typeBadge)
        g2d.drawString(typeBadge, (WIDTH - badgeWidth) / 2, 180)

        // 제목: 48pt 볼드 화이트, 중앙 정렬
        val displayTitle = if (contentSet.title.length > MAX_TITLE_LENGTH) {
            contentSet.title.take(MAX_TITLE_LENGTH) + "..."
        } else {
            contentSet.title
        }
        g2d.font = Font(Font.SANS_SERIF, Font.BOLD, 48)
        g2d.color = Color.WHITE
        val titleMetrics = g2d.fontMetrics
        val titleWidth = titleMetrics.stringWidth(displayTitle)
        g2d.drawString(displayTitle, (WIDTH - titleWidth) / 2, 300)

        // 카테고리: [카테고리] 28pt
        val categoryText = "[${contentSet.category}]"
        g2d.font = Font(Font.SANS_SERIF, Font.PLAIN, 28)
        g2d.color = Color(255, 255, 255, 180)
        val catMetrics = g2d.fontMetrics
        val catWidth = catMetrics.stringWidth(categoryText)
        g2d.drawString(categoryText, (WIDTH - catWidth) / 2, 370)

        // 하단: "PICKLY" 브랜딩 36pt
        g2d.font = Font(Font.SANS_SERIF, Font.BOLD, 36)
        g2d.color = Color(255, 255, 255, 230)
        val brandMetrics = g2d.fontMetrics
        val brandWidth = brandMetrics.stringWidth("PICKLY")
        g2d.drawString("PICKLY", (WIDTH - brandWidth) / 2, 530)

        g2d.dispose()

        val output = ByteArrayOutputStream()
        ImageIO.write(image, "png", output)
        return output.toByteArray()
    }
}
