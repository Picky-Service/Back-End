package com.example.pickly.infrastructure.redis

import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import java.time.Duration
import java.util.UUID

@Service
class RedisService(
    private val redisTemplate: StringRedisTemplate,
) {

    fun get(key: String): String? =
        redisTemplate.opsForValue().get(key)

    fun set(key: String, value: String, ttl: Duration) {
        redisTemplate.opsForValue().set(key, value, ttl)
    }

    fun increment(key: String): Long =
        redisTemplate.opsForValue().increment(key) ?: 0L

    fun delete(key: String): Boolean =
        redisTemplate.delete(key)

    // --- 투표 관련 ---

    fun incrementVoteCount(setId: UUID, itemId: UUID): Long =
        increment("vote:count:$setId:$itemId")

    fun getVoteCount(setId: UUID, itemId: UUID): Long =
        get("vote:count:$setId:$itemId")?.toLongOrNull() ?: 0L

    fun incrementTotalVotes(setId: UUID): Long =
        increment("vote:total:$setId")

    fun getTotalVotes(setId: UUID): Long =
        get("vote:total:$setId")?.toLongOrNull() ?: 0L

    fun getParticipants(setId: UUID): Long =
        get("vote:total:$setId")?.toLongOrNull() ?: 0L

    fun incrementCompletion(setId: UUID): Long =
        increment("vote:completion:$setId")

    fun getCompletion(setId: UUID): Long =
        get("vote:completion:$setId")?.toLongOrNull() ?: 0L

    fun incrementShareCount(setId: UUID): Long =
        increment("share:count:$setId")

    fun getShareCount(setId: UUID): Long =
        get("share:count:$setId")?.toLongOrNull() ?: 0L

    // --- 트렌딩 (투표 velocity) ---

    fun incrementTrendingScore(setId: UUID) {
        val key = "trending:votes"
        redisTemplate.opsForZSet().incrementScore(key, setId.toString(), 1.0)
        // TTL이 설정되어 있지 않으면 24h TTL 부여 (자동 리셋)
        val ttl = redisTemplate.getExpire(key)
        if (ttl == -1L) {
            redisTemplate.expire(key, Duration.ofHours(24))
        }
    }

    fun getTrendingSetIds(limit: Int): List<UUID> {
        val results = redisTemplate.opsForZSet()
            .reverseRange("trending:votes", 0, limit.toLong() - 1)
        return results?.mapNotNull {
            try {
                UUID.fromString(it)
            } catch (_: Exception) {
                null
            }
        } ?: emptyList()
    }

    // --- 피드 캐시 관련 ---

    fun getFeedCache(section: String): String? =
        get("feed:$section")

    fun setFeedCache(section: String, value: String) {
        set("feed:$section", value, Duration.ofMinutes(5))
    }

    // --- OG 이미지 캐시 관련 ---

    fun getOgImageCache(setId: UUID): ByteArray? {
        val encoded = get("og:image:$setId") ?: return null
        return java.util.Base64.getDecoder().decode(encoded)
    }

    fun setOgImageCache(setId: UUID, image: ByteArray) {
        val encoded = java.util.Base64.getEncoder().encodeToString(image)
        set("og:image:$setId", encoded, Duration.ofHours(1))
    }

    // --- 랭킹 캐시 관련 ---

    fun getRankingCache(key: String): String? =
        get("ranking:$key")

    fun setRankingCache(key: String, value: String) {
        set("ranking:$key", value, Duration.ofMinutes(5))
    }
}
