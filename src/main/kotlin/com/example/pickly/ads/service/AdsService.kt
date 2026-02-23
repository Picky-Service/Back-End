package com.example.pickly.ads.service

import com.example.pickly.ads.dto.AdAvailabilityResponse
import com.example.pickly.ads.dto.AdImpressionRequest
import com.example.pickly.ads.dto.AdImpressionResponse
import com.example.pickly.ads.dto.AdType
import com.example.pickly.infrastructure.redis.RedisService
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.Duration
import java.util.UUID

@Service
class AdsService(
    private val redisService: RedisService,
) {

    companion object {
        private const val MAX_INTERSTITIAL_PER_DAY = 5L
    }

    fun recordImpression(userId: UUID, request: AdImpressionRequest): AdImpressionResponse {
        val today = LocalDate.now(ZoneOffset.UTC)
        val key = "ad:impression:${request.adType}:$userId:$today"

        // 인터스티셜은 일일 5회 제한
        if (request.adType == AdType.INTERSTITIAL) {
            val currentCount = redisService.get(key)?.toLongOrNull() ?: 0L
            if (currentCount >= MAX_INTERSTITIAL_PER_DAY) {
                return AdImpressionResponse(recorded = false)
            }
        }

        val count = redisService.increment(key)

        // 키에 TTL이 없으면 자정까지 TTL 설정 (첫 increment 시)
        if (count == 1L) {
            redisService.set(key, count.toString(), Duration.ofDays(1))
        }

        return AdImpressionResponse(recorded = true)
    }

    fun getAvailability(userId: UUID): AdAvailabilityResponse {
        val today = LocalDate.now(ZoneOffset.UTC)
        val key = "ad:impression:${AdType.INTERSTITIAL}:$userId:$today"
        val currentCount = redisService.get(key)?.toLongOrNull() ?: 0L
        val remaining = (MAX_INTERSTITIAL_PER_DAY - currentCount).coerceAtLeast(0L)

        return AdAvailabilityResponse(
            interstitialToday = currentCount,
            interstitialRemaining = remaining,
            canShowInterstitial = remaining > 0,
        )
    }
}
