package com.example.pickly.vote.service

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.user.domain.User
import com.example.pickly.user.repository.UserRepository
import com.example.pickly.vote.dto.BalancePlayResponse
import com.example.pickly.vote.dto.BalanceResultResponse
import com.example.pickly.vote.dto.BracketMatchResponse
import com.example.pickly.vote.dto.BracketResponse
import com.example.pickly.vote.dto.BracketRoundResponse
import com.example.pickly.vote.dto.MatchupResponse
import com.example.pickly.vote.dto.PlayItemResponse
import com.example.pickly.vote.dto.RankingPlayResponse
import com.example.pickly.vote.dto.WorldCupPlayResponse
import com.example.pickly.vote.repository.VoteRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class PlayService(
    private val contentSetRepository: ContentSetRepository,
    private val userRepository: UserRepository,
    private val voteRepository: VoteRepository,
) {

    @Transactional(readOnly = true)
    fun getWorldCupPlay(setId: UUID, userId: UUID): WorldCupPlayResponse {
        val contentSet = findApprovedSet(setId)

        if (contentSet.type != ContentType.WORLDCUP) {
            throw BusinessException(ErrorCode.INVALID_INPUT)
        }

        val items = contentSet.items.sortedBy { it.position }
        val shuffled = items.shuffled()

        // 16강 토너먼트: 총 4라운드(16강, 8강, 4강, 결승), 총 15경기
        val totalRounds = 4
        val totalMatches = 15

        val playItems = shuffled.map { PlayItemResponse.from(it) }

        // 1라운드(16강) 매치업 8개 생성
        val initialMatchups = (0 until 8).map { i ->
            MatchupResponse(
                matchNumber = i + 1,
                itemA = playItems[i * 2],
                itemB = playItems[i * 2 + 1],
            )
        }

        return WorldCupPlayResponse(
            setId = contentSet.setId!!,
            type = contentSet.type,
            title = contentSet.title,
            totalRounds = totalRounds,
            totalMatches = totalMatches,
            items = playItems,
            initialMatchups = initialMatchups,
        )
    }

    @Transactional(readOnly = true)
    fun getBracket(setId: UUID, userId: UUID): BracketResponse {
        val contentSet = findApprovedSet(setId)

        if (contentSet.type != ContentType.WORLDCUP) {
            throw BusinessException(ErrorCode.INVALID_INPUT)
        }

        val user = findUser(userId)
        val votes = voteRepository.findByUserAndContentSet(user, contentSet)

        // 라운드별로 그룹핑하여 브래킷 구성
        val votesByRound = votes.groupBy { it.round ?: 0 }

        val rounds = votesByRound.entries
            .sortedBy { it.key }
            .map { (round, roundVotes) ->
                BracketRoundResponse(
                    round = round,
                    matches = roundVotes
                        .sortedBy { it.matchNumber ?: 0 }
                        .map { vote ->
                            BracketMatchResponse(
                                matchNumber = vote.matchNumber ?: 0,
                                itemA = PlayItemResponse.from(vote.winnerItem),
                                itemB = PlayItemResponse.from(vote.loserItem),
                                winnerId = vote.winnerItem.itemId,
                                round = round,
                            )
                        },
                )
            }

        return BracketResponse(rounds = rounds)
    }

    @Transactional(readOnly = true)
    fun getBalancePlay(setId: UUID, userId: UUID): BalancePlayResponse {
        val contentSet = findApprovedSet(setId)

        if (contentSet.type != ContentType.BALANCE) {
            throw BusinessException(ErrorCode.INVALID_INPUT)
        }

        val items = contentSet.items.sortedBy { it.position }
        val itemA = items[0]
        val itemB = items[1]

        val user = findUser(userId)
        val alreadyVoted = voteRepository.existsByUserAndContentSet(user, contentSet)

        // 투표 완료 시 결과도 함께 반환
        val result = if (alreadyVoted) {
            buildBalanceResult(contentSet, user)
        } else {
            null
        }

        return BalancePlayResponse(
            setId = contentSet.setId!!,
            type = contentSet.type,
            title = contentSet.title,
            itemA = PlayItemResponse.from(itemA),
            itemB = PlayItemResponse.from(itemB),
            alreadyVoted = alreadyVoted,
            result = result,
        )
    }

    private fun buildBalanceResult(contentSet: ContentSet, user: User): BalanceResultResponse {
        val items = contentSet.items.sortedBy { it.position }
        val itemA = items[0]
        val itemB = items[1]

        val itemACount = voteRepository.countByContentSetAndWinnerItem(contentSet, itemA)
        val itemBCount = voteRepository.countByContentSetAndWinnerItem(contentSet, itemB)
        val totalVotes = itemACount + itemBCount

        val itemAPercentage = if (totalVotes > 0) itemACount.toDouble() / totalVotes * 100 else 0.0
        val itemBPercentage = if (totalVotes > 0) itemBCount.toDouble() / totalVotes * 100 else 0.0

        // 이 사용자가 선택한 아이템 조회
        val userVotes = voteRepository.findByUserAndContentSet(user, contentSet)
        val myChoiceItemId = userVotes.firstOrNull()?.winnerItem?.itemId

        return BalanceResultResponse(
            itemACount = itemACount,
            itemAPercentage = itemAPercentage,
            itemBCount = itemBCount,
            itemBPercentage = itemBPercentage,
            totalVotes = totalVotes,
            myChoiceItemId = myChoiceItemId,
        )
    }

    @Transactional(readOnly = true)
    fun getRankingPlay(setId: UUID, userId: UUID): RankingPlayResponse {
        val contentSet = findApprovedSet(setId)

        if (contentSet.type != ContentType.RANKING) {
            throw BusinessException(ErrorCode.INVALID_INPUT)
        }

        val items = contentSet.items.sortedBy { it.position }
        val shuffled = items.shuffled()
        val playItems = shuffled.map { PlayItemResponse.from(it) }

        val user = findUser(userId)
        val alreadyVoted = voteRepository.existsByUserAndContentSet(user, contentSet)

        return RankingPlayResponse(
            setId = contentSet.setId!!,
            type = contentSet.type,
            title = contentSet.title,
            items = playItems,
            alreadyVoted = alreadyVoted,
        )
    }

    private fun findApprovedSet(setId: UUID): ContentSet {
        val contentSet = contentSetRepository.findByIdWithItems(setId)
            ?: throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)

        if (contentSet.status != ContentStatus.APPROVED) {
            throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)
        }

        return contentSet
    }

    private fun findUser(userId: UUID): User {
        return userRepository.findById(userId)
            .orElseThrow { BusinessException(ErrorCode.USER_NOT_FOUND) }
    }
}
