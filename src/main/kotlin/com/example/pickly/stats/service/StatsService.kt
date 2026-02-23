package com.example.pickly.stats.service

import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.SetStats
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.content.repository.SetStatsRepository
import com.example.pickly.infrastructure.redis.RedisService
import org.slf4j.LoggerFactory
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import kotlin.math.abs

@Service
class StatsService(
    private val contentSetRepository: ContentSetRepository,
    private val setStatsRepository: SetStatsRepository,
    private val redisService: RedisService,
) {

    private val log = LoggerFactory.getLogger(StatsService::class.java)

    /**
     * 모든 APPROVED 콘텐츠의 통계를 Redis에서 읽어 재집계한다.
     * 페이지 단위로 처리하여 메모리 부담을 줄인다.
     */
    @Transactional
    fun recalculate() {
        var page = 0
        val size = 100
        do {
            val pageResult = contentSetRepository.findByStatus(
                ContentStatus.APPROVED,
                PageRequest.of(page, size),
            )
            pageResult.content.forEach { contentSet ->
                try {
                    recalculateSet(contentSet.setId!!)
                } catch (e: Exception) {
                    log.error("통계 재집계 실패: setId=${contentSet.setId}", e)
                }
            }
            page++
        } while (pageResult.hasNext())

        log.info("전체 통계 재집계 완료")
    }

    /**
     * 단일 ContentSet의 통계를 Redis에서 읽어 재집계한다.
     *
     * Redis 키 형식: "vote:count:{setId}:{itemId}"
     * controversyScore = 1 - |winRate - 0.5| * 2
     *   -> 50:50에 가까울수록 1.0 (논쟁적), 한쪽으로 치우칠수록 0.0
     */
    @Transactional
    fun recalculateSet(setId: UUID) {
        val contentSet = contentSetRepository.findByIdWithItems(setId) ?: return

        val items = contentSet.items
        if (items.isEmpty()) return

        // Redis에서 각 아이템의 투표 수를 읽어온다
        val voteCounts = items.associate { item ->
            item.itemId!! to (redisService.get("vote:count:$setId:${item.itemId}")?.toLongOrNull() ?: 0L)
        }

        val totalVotes = voteCounts.values.sum()
        val shareCount = redisService.get("share:count:$setId")?.toLongOrNull() ?: 0L
        val completionCount = redisService.get("vote:completion:$setId")?.toLongOrNull() ?: 0L

        for (item in items) {
            val itemId = item.itemId!!
            val winCount = voteCounts[itemId] ?: 0L
            val winRate = if (totalVotes > 0) winCount.toDouble() / totalVotes else 0.5
            val controversyScore = 1.0 - abs(winRate - 0.5) * 2.0

            // 기존 통계가 있으면 업데이트, 없으면 생성
            val stats = setStatsRepository.findByContentSetAndItem(contentSet, item)
                ?: SetStats(
                    contentSet = contentSet,
                    item = item,
                )

            stats.winCount = winCount
            stats.totalMatchups = totalVotes
            stats.controversyScore = controversyScore
            stats.shareCount = shareCount
            stats.completionCount = completionCount

            setStatsRepository.save(stats)
        }
    }
}
