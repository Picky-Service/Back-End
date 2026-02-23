package com.example.pickly.stats.scheduler

import com.example.pickly.stats.service.StatsService
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class StatsScheduler(
    private val statsService: StatsService,
) {

    private val log = LoggerFactory.getLogger(StatsScheduler::class.java)

    /**
     * 5분 주기로 전체 APPROVED 콘텐츠의 통계를 재집계한다.
     */
    @Scheduled(fixedRate = 300_000)
    fun recalculate() {
        log.info("통계 배치 재집계 시작")
        statsService.recalculate()
    }
}
