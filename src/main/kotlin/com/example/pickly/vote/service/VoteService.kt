package com.example.pickly.vote.service

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.infrastructure.event.EventLoggingService
import com.example.pickly.infrastructure.redis.RedisService
import com.example.pickly.user.domain.User
import com.example.pickly.user.repository.UserRepository
import com.example.pickly.vote.domain.Vote
import com.example.pickly.vote.dto.RankingVoteRequest
import com.example.pickly.vote.dto.RealTimeResultResponse
import com.example.pickly.vote.dto.VoteItemResult
import com.example.pickly.vote.dto.VoteRequest
import com.example.pickly.vote.dto.VoteResponse
import com.example.pickly.vote.repository.VoteRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID

@Service
class VoteService(
    private val contentSetRepository: ContentSetRepository,
    private val voteRepository: VoteRepository,
    private val userRepository: UserRepository,
    private val redisService: RedisService,
    private val eventLoggingService: EventLoggingService,
) {

    @Transactional
    fun vote(userId: UUID, request: VoteRequest): VoteResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { BusinessException(ErrorCode.USER_NOT_FOUND) }

        val contentSet = contentSetRepository.findByIdWithItems(request.setId)
            ?: throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)

        // 승인된 콘텐츠만 투표 가능
        if (contentSet.status != ContentStatus.APPROVED) {
            throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)
        }

        // 랭킹 타입은 별도 엔드포인트(rankingVote)를 사용해야 함
        if (contentSet.type == ContentType.RANKING) {
            throw BusinessException(ErrorCode.INVALID_INPUT)
        }

        val setId = contentSet.setId!!
        val itemIds = contentSet.items.map { it.itemId!! }.toSet()

        // winner/loser 아이템이 해당 세트에 속하는지 검증
        if (request.winnerItemId !in itemIds || request.loserItemId !in itemIds) {
            throw BusinessException(ErrorCode.INVALID_INPUT)
        }

        if (request.winnerItemId == request.loserItemId) {
            throw BusinessException(ErrorCode.INVALID_INPUT)
        }

        // 중복 투표 체크: 게임 타입에 따라 다른 기준 적용
        checkDuplicateVote(contentSet.type, user, contentSet, request)

        val winnerItem = contentSet.items.first { it.itemId == request.winnerItemId }
        val loserItem = contentSet.items.first { it.itemId == request.loserItemId }

        val vote = voteRepository.save(
            Vote(
                user = user,
                contentSet = contentSet,
                round = request.round,
                matchNumber = request.matchNumber,
                winnerItem = winnerItem,
                loserItem = loserItem,
            ),
        )

        // Redis 실시간 카운트 업데이트
        redisService.incrementVoteCount(setId, request.winnerItemId)
        redisService.incrementTotalVotes(setId)

        // 스트릭 업데이트
        updateStreak(user)

        // 완주 체크
        // 월드컵: 결승전(round=1, matchNumber=1) 완료 시
        // 밸런스: 1회 투표 = 완주
        if (contentSet.type == ContentType.BALANCE ||
            (contentSet.type == ContentType.WORLDCUP && request.round == 1 && request.matchNumber == 1)
        ) {
            redisService.incrementCompletion(setId)
        }

        // GA4 이벤트 로깅
        eventLoggingService.logVote(userId, setId, request.winnerItemId, contentSet.type.name)

        // 트렌딩 점수 업데이트
        redisService.incrementTrendingScore(setId)

        // 실시간 결과 빌드
        val realTimeResult = buildRealTimeResult(contentSet, request.winnerItemId)

        return VoteResponse(
            voteId = vote.voteId!!,
            realTimeResult = realTimeResult,
        )
    }

    @Transactional
    fun rankingVote(userId: UUID, request: RankingVoteRequest): VoteResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { BusinessException(ErrorCode.USER_NOT_FOUND) }

        val contentSet = contentSetRepository.findByIdWithItems(request.setId)
            ?: throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)

        if (contentSet.status != ContentStatus.APPROVED) {
            throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)
        }

        if (contentSet.type != ContentType.RANKING) {
            throw BusinessException(ErrorCode.INVALID_INPUT)
        }

        val setId = contentSet.setId!!
        val itemIds = contentSet.items.map { it.itemId!! }.toSet()
        val itemMap = contentSet.items.associateBy { it.itemId!! }

        // 모든 순위 아이템이 해당 세트에 속하는지 검증
        if (!itemIds.containsAll(request.rankedItemIds)) {
            throw BusinessException(ErrorCode.INVALID_INPUT)
        }

        // 중복 아이템 검증
        if (request.rankedItemIds.toSet().size != request.rankedItemIds.size) {
            throw BusinessException(ErrorCode.INVALID_INPUT)
        }

        // 모든 아이템이 순위에 포함되어야 함
        if (request.rankedItemIds.size != itemIds.size) {
            throw BusinessException(ErrorCode.INVALID_ITEM_COUNT)
        }

        // 중복 투표 체크: 한 세트에 한 번만 제출 가능
        if (voteRepository.existsByUserAndContentSet(user, contentSet)) {
            throw BusinessException(ErrorCode.ALREADY_VOTED)
        }

        // 순위에서 모든 쌍별 비교 투표 생성
        var lastVote: Vote? = null
        for (i in request.rankedItemIds.indices) {
            for (j in (i + 1) until request.rankedItemIds.size) {
                val winnerId = request.rankedItemIds[i]
                val loserId = request.rankedItemIds[j]

                lastVote = voteRepository.save(
                    Vote(
                        user = user,
                        contentSet = contentSet,
                        round = i + 1,
                        matchNumber = j + 1,
                        winnerItem = itemMap[winnerId]!!,
                        loserItem = itemMap[loserId]!!,
                    ),
                )

                redisService.incrementVoteCount(setId, winnerId)
                redisService.incrementTotalVotes(setId)
            }
        }

        // 완주 카운트 증가
        redisService.incrementCompletion(setId)

        // 트렌딩 점수 업데이트
        redisService.incrementTrendingScore(setId)

        // 스트릭 업데이트
        updateStreak(user)

        // GA4 이벤트 로깅 (1위 아이템 기준)
        eventLoggingService.logVote(userId, setId, request.rankedItemIds.first(), ContentType.RANKING.name)

        // 실시간 결과 빌드
        val realTimeResult = buildRealTimeResult(contentSet, request.rankedItemIds.first())

        return VoteResponse(
            voteId = lastVote!!.voteId!!,
            realTimeResult = realTimeResult,
        )
    }

    private fun checkDuplicateVote(
        type: ContentType,
        user: User,
        contentSet: ContentSet,
        request: VoteRequest,
    ) {
        val alreadyVoted = when (type) {
            // 월드컵: 같은 라운드+매치 조합에 대한 중복 체크
            ContentType.WORLDCUP -> voteRepository.existsByUserAndContentSetAndRoundAndMatchNumber(
                user, contentSet, request.round, request.matchNumber,
            )
            // 밸런스: 세트 전체에 대해 1회만 투표 가능
            ContentType.BALANCE -> voteRepository.existsByUserAndContentSet(user, contentSet)
            // 랭킹: Phase 2 -- 현재는 밸런스와 동일한 로직 적용
            ContentType.RANKING -> voteRepository.existsByUserAndContentSet(user, contentSet)
        }

        if (alreadyVoted) {
            throw BusinessException(ErrorCode.ALREADY_VOTED)
        }
    }

    private fun updateStreak(user: User) {
        val todayUtc = LocalDate.now(ZoneOffset.UTC)
        val lastActive = user.lastActiveDate

        when {
            lastActive == todayUtc -> {
                // 오늘 이미 활동 -- 스트릭 변경 없음
            }
            lastActive == todayUtc.minusDays(1) -> {
                // 어제 활동 -- 연속 스트릭 증가
                user.streakCount += 1
                user.lastActiveDate = todayUtc
            }
            else -> {
                // 이틀 이상 공백 또는 첫 활동 -- 스트릭 리셋
                user.streakCount = 1
                user.lastActiveDate = todayUtc
            }
        }
    }

    private fun buildRealTimeResult(
        contentSet: ContentSet,
        myChoiceItemId: UUID,
    ): RealTimeResultResponse {
        val setId = contentSet.setId!!
        val totalVotes = redisService.getTotalVotes(setId)

        val items = contentSet.items.map { item ->
            val voteCount = redisService.getVoteCount(setId, item.itemId!!)
            VoteItemResult(
                itemId = item.itemId!!,
                text = item.text,
                voteCount = voteCount,
                percentage = if (totalVotes > 0) voteCount.toDouble() / totalVotes * 100.0 else 0.0,
            )
        }

        return RealTimeResultResponse(
            setId = setId,
            type = contentSet.type,
            items = items,
            totalVotes = totalVotes,
            myChoice = myChoiceItemId,
        )
    }
}
