package com.example.pickly.vote.service

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.common.service.MessageService
import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.Item
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.infrastructure.redis.RedisService
import com.example.pickly.user.domain.User
import com.example.pickly.user.repository.UserRepository
import com.example.pickly.user.domain.Gender
import com.example.pickly.vote.dto.AgeGroupComparisonItem
import com.example.pickly.vote.dto.BalanceAgeGroupComparison
import com.example.pickly.vote.dto.BalanceCountryComparison
import com.example.pickly.vote.dto.BalanceGenderComparison
import com.example.pickly.vote.dto.BalanceItemResult
import com.example.pickly.vote.dto.BalanceResultDetailResponse
import com.example.pickly.vote.dto.BracketMatchResponse
import com.example.pickly.vote.dto.BracketRoundResponse
import com.example.pickly.vote.dto.ControversialMatchup
import com.example.pickly.vote.dto.CountryComparisonItem
import com.example.pickly.vote.dto.GenderComparisonItem
import com.example.pickly.vote.dto.GlobalRankingItem
import com.example.pickly.vote.dto.PlayItemResponse
import com.example.pickly.vote.dto.RankingResultResponse
import com.example.pickly.vote.dto.WorldCupResultResponse
import com.example.pickly.vote.domain.Vote
import com.example.pickly.vote.repository.VoteRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class ResultService(
    private val contentSetRepository: ContentSetRepository,
    private val voteRepository: VoteRepository,
    private val userRepository: UserRepository,
    private val redisService: RedisService,
    private val messageService: MessageService,
) {

    @Transactional(readOnly = true)
    fun getWorldCupResult(setId: UUID, userId: UUID): WorldCupResultResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { BusinessException(ErrorCode.USER_NOT_FOUND) }

        val contentSet = contentSetRepository.findByIdWithItems(setId)
            ?: throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)

        if (contentSet.status != ContentStatus.APPROVED) {
            throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)
        }

        val itemMap = contentSet.items.associateBy { it.itemId!! }

        // 내 투표 기록
        val myVotes = voteRepository.findByUserAndContentSet(user, contentSet)

        // 내 최종 우승 (결승 = round 1)
        val myFinalVote = myVotes.find { it.round == 1 && it.matchNumber == 1 }
        val myTopPick = myFinalVote?.winnerItem?.let { PlayItemResponse.from(it) }

        // 내 브래킷 구성
        val myBracket = buildMyBracket(myVotes, itemMap)

        // 글로벌 랭킹: 아이템별 승리 횟수 기반
        val globalRanking = buildGlobalRanking(contentSet, itemMap)

        // 가장 논쟁적인 매치업
        val mostControversial = findMostControversialMatchup(contentSet, itemMap)

        // 국가별 비교: 결승(round=1) 기준 각 국가의 1위
        val countryComparison = buildWorldCupCountryComparison(contentSet, itemMap)

        // 성별별 비교: 결승(round=1) 기준 각 성별의 1위
        val genderComparison = buildWorldCupGenderComparison(contentSet, itemMap)

        // 연령대별 비교: 결승(round=1) 기준 각 연령대의 1위
        val ageGroupComparison = buildWorldCupAgeGroupComparison(contentSet, itemMap)

        val totalParticipants = redisService.getCompletion(setId)

        return WorldCupResultResponse(
            myTopPick = myTopPick,
            myBracket = myBracket,
            globalRanking = globalRanking,
            mostControversial = mostControversial,
            countryComparison = countryComparison,
            genderComparison = genderComparison,
            ageGroupComparison = ageGroupComparison,
            totalParticipants = totalParticipants,
        )
    }

    @Transactional(readOnly = true)
    fun getBalanceResult(setId: UUID, userId: UUID): BalanceResultDetailResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { BusinessException(ErrorCode.USER_NOT_FOUND) }

        val contentSet = contentSetRepository.findByIdWithItems(setId)
            ?: throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)

        if (contentSet.status != ContentStatus.APPROVED) {
            throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)
        }

        // 밸런스 게임은 아이템이 정확히 2개
        val items = contentSet.items.sortedBy { it.position }
        val itemA = items[0]
        val itemB = items[1]

        // 내 투표 확인
        val myVotes = voteRepository.findByUserAndContentSet(user, contentSet)
        val myChoice = myVotes.firstOrNull()?.winnerItem?.itemId

        // Redis에서 실시간 투표 수 조회
        val totalVotes = redisService.getTotalVotes(setId)
        val itemACount = redisService.getVoteCount(setId, itemA.itemId!!)
        val itemBCount = redisService.getVoteCount(setId, itemB.itemId!!)

        val itemAResult = BalanceItemResult(
            itemId = itemA.itemId!!,
            text = itemA.text,
            count = itemACount,
            percentage = if (totalVotes > 0) itemACount.toDouble() / totalVotes * 100.0 else 0.0,
        )

        val itemBResult = BalanceItemResult(
            itemId = itemB.itemId!!,
            text = itemB.text,
            count = itemBCount,
            percentage = if (totalVotes > 0) itemBCount.toDouble() / totalVotes * 100.0 else 0.0,
        )

        // 국가별 비교
        val countryComparison = buildBalanceCountryComparison(contentSet, itemA, itemB)

        // 성별별 비교
        val genderComparison = buildBalanceGenderComparison(contentSet, itemA, itemB)

        // 연령대별 비교
        val ageGroupComparison = buildBalanceAgeGroupComparison(contentSet, itemA, itemB)

        return BalanceResultDetailResponse(
            myChoice = myChoice,
            itemA = itemAResult,
            itemB = itemBResult,
            countryComparison = countryComparison,
            genderComparison = genderComparison,
            ageGroupComparison = ageGroupComparison,
            totalVotes = totalVotes,
        )
    }

    @Transactional(readOnly = true)
    fun getRankingResult(setId: UUID, userId: UUID): RankingResultResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { BusinessException(ErrorCode.USER_NOT_FOUND) }

        val contentSet = contentSetRepository.findByIdWithItems(setId)
            ?: throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)

        if (contentSet.status != ContentStatus.APPROVED) {
            throw BusinessException(ErrorCode.CONTENT_NOT_FOUND)
        }

        val itemMap = contentSet.items.associateBy { it.itemId!! }

        // 내 순위 복원: 쌍별 투표에서 원래 순위를 역추적
        val myVotes = voteRepository.findByUserAndContentSet(user, contentSet)
        val myRanking = if (myVotes.isNotEmpty()) {
            reconstructRanking(myVotes, itemMap)
        } else {
            null
        }

        // 글로벌 랭킹: 아이템별 승리 횟수 기반 (월드컵과 동일)
        val globalRanking = buildGlobalRanking(contentSet, itemMap)

        val totalParticipants = redisService.getCompletion(setId)

        // 인구통계별 비교: 전체 투표 기준 (round 필터 없이)
        val countryComparison = extractTopPickByCountry(
            voteRepository.countWinsByCountry(contentSet), itemMap,
        )
        val genderComparison = extractTopPickByGender(
            voteRepository.countWinsByGender(contentSet), itemMap,
        )
        val ageGroupComparison = extractTopPickByAgeGroup(
            voteRepository.countWinsByAgeGroup(contentSet), itemMap,
        )

        return RankingResultResponse(
            myRanking = myRanking,
            globalRanking = globalRanking,
            totalParticipants = totalParticipants,
            countryComparison = countryComparison,
            genderComparison = genderComparison,
            ageGroupComparison = ageGroupComparison,
        )
    }

    /**
     * 쌍별 투표에서 사용자의 원래 순위를 복원한다.
     * round = 승자의 순위 위치, matchNumber = 패자의 순위 위치.
     * 각 round의 winner가 해당 순위의 아이템이며, 마지막 순위 아이템은 winner로 나타나지 않는다.
     */
    private fun reconstructRanking(
        votes: List<Vote>,
        itemMap: Map<UUID, Item>,
    ): List<PlayItemResponse> {
        val rankToItemId = mutableMapOf<Int, UUID>()
        val allItemIds = mutableSetOf<UUID>()

        for (vote in votes) {
            val winnerRank = vote.round ?: continue
            rankToItemId[winnerRank] = vote.winnerItem.itemId!!
            allItemIds.add(vote.winnerItem.itemId!!)
            allItemIds.add(vote.loserItem.itemId!!)
        }

        // 마지막 순위 아이템: winner로 한 번도 등장하지 않은 아이템
        val lastItemId = allItemIds.minus(rankToItemId.values.toSet()).firstOrNull()
        if (lastItemId != null) {
            val maxRank = (rankToItemId.keys.maxOrNull() ?: 0) + 1
            rankToItemId[maxRank] = lastItemId
        }

        return rankToItemId.toSortedMap().values.mapNotNull { itemId ->
            itemMap[itemId]?.let { PlayItemResponse.from(it) }
        }
    }

    // --- Private helpers ---

    private fun buildMyBracket(
        myVotes: List<Vote>,
        itemMap: Map<UUID, Item>,
    ): List<BracketRoundResponse> {
        // 라운드별로 그룹화하여 브래킷 구성
        return myVotes
            .filter { it.round != null }
            .groupBy { it.round!! }
            .toSortedMap(compareByDescending { it }) // 16강(8) → 8강(4) → 4강(2) → 결승(1) 순
            .map { (round, votes) ->
                BracketRoundResponse(
                    round = round,
                    matches = votes.sortedBy { it.matchNumber }.map { vote ->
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
    }

    private fun buildGlobalRanking(
        contentSet: ContentSet,
        itemMap: Map<UUID, Item>,
    ): List<GlobalRankingItem> {
        val winCounts = voteRepository.countWinsByItem(contentSet)
        val totalMatchups = voteRepository.countByContentSet(contentSet)

        // itemId -> winCount 맵 구성
        val winCountMap = winCounts.associate { row ->
            val itemId = row[0] as UUID
            val count = row[1] as Long
            itemId to count
        }

        // 모든 아이템에 대해 랭킹 생성 (승리 0회 포함)
        return contentSet.items
            .map { item ->
                val winCount = winCountMap[item.itemId!!] ?: 0L
                val winRate = if (totalMatchups > 0) winCount.toDouble() / totalMatchups * 100.0 else 0.0
                Triple(item, winCount, winRate)
            }
            .sortedByDescending { it.second }
            .mapIndexed { index, (item, winCount, winRate) ->
                GlobalRankingItem(
                    rank = index + 1,
                    itemId = item.itemId!!,
                    text = item.text,
                    imageUrl = item.imageUrl,
                    winCount = winCount,
                    winRate = winRate,
                )
            }
    }

    /**
     * 가장 논쟁적인 매치업 찾기.
     * 동일한 두 아이템이 맞붙은 투표에서 승/패 비율이 50:50에 가장 가까운 조합을 반환한다.
     */
    private fun findMostControversialMatchup(
        contentSet: ContentSet,
        itemMap: Map<UUID, Item>,
    ): ControversialMatchup? {
        val votes = voteRepository.findByContentSet(contentSet)
        if (votes.isEmpty()) return null

        // (정렬된 아이템 쌍) -> (winnerItemId -> count) 형태로 집계
        data class MatchupKey(val itemA: UUID, val itemB: UUID)

        val matchupCounts = mutableMapOf<MatchupKey, MutableMap<UUID, Long>>()

        for (vote in votes) {
            val winnerId = vote.winnerItem.itemId!!
            val loserId = vote.loserItem.itemId!!
            // 항상 작은 UUID가 itemA로 오도록 정규화
            val key = if (winnerId < loserId) {
                MatchupKey(winnerId, loserId)
            } else {
                MatchupKey(loserId, winnerId)
            }
            val counts = matchupCounts.getOrPut(key) { mutableMapOf() }
            counts[winnerId] = (counts[winnerId] ?: 0L) + 1L
        }

        // controversy_score = 1 - |winRate - 0.5| * 2 (50:50에 가까울수록 높음)
        var bestMatchup: MatchupKey? = null
        var bestScore = -1.0

        for ((key, counts) in matchupCounts) {
            val totalForMatchup = counts.values.sum()
            if (totalForMatchup < 2) continue // 최소 2회 이상 맞붙어야 의미 있음

            val aWins = counts[key.itemA] ?: 0L
            val winRate = aWins.toDouble() / totalForMatchup
            val score = 1.0 - Math.abs(winRate - 0.5) * 2.0

            if (score > bestScore) {
                bestScore = score
                bestMatchup = key
            }
        }

        val matchup = bestMatchup ?: return null
        val counts = matchupCounts[matchup] ?: return null
        val itemA = itemMap[matchup.itemA] ?: return null
        val itemB = itemMap[matchup.itemB] ?: return null

        return ControversialMatchup(
            itemA = PlayItemResponse.from(itemA),
            itemB = PlayItemResponse.from(itemB),
            itemAWins = counts[matchup.itemA] ?: 0L,
            itemBWins = counts[matchup.itemB] ?: 0L,
        )
    }

    /**
     * 월드컵 국가별 비교: 결승전(round=1) 투표에서 각 국가별로 가장 많이 선택된 아이템.
     */
    private fun buildWorldCupCountryComparison(
        contentSet: ContentSet,
        itemMap: Map<UUID, Item>,
    ): List<CountryComparisonItem> {
        val rows = voteRepository.countWinsByCountryAndRound(contentSet, round = 1)
        return extractTopPickByCountry(rows, itemMap)
    }

    /**
     * 밸런스 국가별 비교: 각 국가별 아이템A/B 투표 비율.
     */
    private fun buildBalanceCountryComparison(
        contentSet: ContentSet,
        itemA: Item,
        itemB: Item,
    ): List<BalanceCountryComparison> {
        val rows = voteRepository.countWinsByCountry(contentSet)

        // country -> { itemId -> count } 맵 구성
        val countryMap = mutableMapOf<String, MutableMap<UUID, Long>>()
        for (row in rows) {
            val country = row[0] as? String ?: continue
            val itemId = row[1] as UUID
            val count = row[2] as Long
            countryMap.getOrPut(country) { mutableMapOf() }[itemId] = count
        }

        return countryMap.map { (country, counts) ->
            val totalForCountry = counts.values.sum()
            val aCount = counts[itemA.itemId!!] ?: 0L
            val bCount = counts[itemB.itemId!!] ?: 0L

            BalanceCountryComparison(
                country = country,
                itemAPercentage = if (totalForCountry > 0) aCount.toDouble() / totalForCountry * 100.0 else 0.0,
                itemBPercentage = if (totalForCountry > 0) bCount.toDouble() / totalForCountry * 100.0 else 0.0,
            )
        }
    }

    /**
     * 국가별 rows ([country, itemId, count])에서 각 국가의 최다 선택 아이템 추출.
     * rows는 ORDER BY country, cnt DESC로 정렬되어 있으므로 각 country의 첫 행이 top pick이다.
     */
    private fun extractTopPickByCountry(
        rows: List<Array<Any>>,
        itemMap: Map<UUID, Item>,
    ): List<CountryComparisonItem> {
        val seen = mutableSetOf<String>()
        val result = mutableListOf<CountryComparisonItem>()

        for (row in rows) {
            val country = row[0] as? String ?: continue
            if (country in seen) continue
            seen.add(country)

            val itemId = row[1] as UUID
            val item = itemMap[itemId] ?: continue

            result.add(
                CountryComparisonItem(
                    country = country,
                    topPickItemId = itemId,
                    topPickText = item.text,
                ),
            )
        }

        return result
    }

    // --- Gender comparison helpers ---

    private fun buildWorldCupGenderComparison(
        contentSet: ContentSet,
        itemMap: Map<UUID, Item>,
    ): List<GenderComparisonItem> {
        val rows = voteRepository.countWinsByGenderAndRound(contentSet, round = 1)
        return extractTopPickByGender(rows, itemMap)
    }

    private fun buildBalanceGenderComparison(
        contentSet: ContentSet,
        itemA: Item,
        itemB: Item,
    ): List<BalanceGenderComparison> {
        val rows = voteRepository.countWinsByGender(contentSet)

        val genderMap = mutableMapOf<Gender, MutableMap<UUID, Long>>()
        for (row in rows) {
            val gender = row[0] as? Gender ?: continue
            val itemId = row[1] as UUID
            val count = row[2] as Long
            genderMap.getOrPut(gender) { mutableMapOf() }[itemId] = count
        }

        return genderMap.map { (gender, counts) ->
            val total = counts.values.sum()
            val aCount = counts[itemA.itemId!!] ?: 0L
            val bCount = counts[itemB.itemId!!] ?: 0L

            BalanceGenderComparison(
                gender = gender,
                itemAPercentage = if (total > 0) aCount.toDouble() / total * 100.0 else 0.0,
                itemBPercentage = if (total > 0) bCount.toDouble() / total * 100.0 else 0.0,
            )
        }
    }

    private fun extractTopPickByGender(
        rows: List<Array<Any>>,
        itemMap: Map<UUID, Item>,
    ): List<GenderComparisonItem> {
        val seen = mutableSetOf<Gender>()
        val result = mutableListOf<GenderComparisonItem>()

        for (row in rows) {
            val gender = row[0] as? Gender ?: continue
            if (gender in seen) continue
            seen.add(gender)

            val itemId = row[1] as UUID
            val item = itemMap[itemId] ?: continue

            result.add(
                GenderComparisonItem(
                    gender = gender,
                    topPickItemId = itemId,
                    topPickText = item.text,
                ),
            )
        }

        return result
    }

    // --- Age group comparison helpers ---

    private fun buildWorldCupAgeGroupComparison(
        contentSet: ContentSet,
        itemMap: Map<UUID, Item>,
    ): List<AgeGroupComparisonItem> {
        val rows = voteRepository.countWinsByAgeGroupAndRound(contentSet, round = 1)
        return extractTopPickByAgeGroup(rows, itemMap)
    }

    private fun buildBalanceAgeGroupComparison(
        contentSet: ContentSet,
        itemA: Item,
        itemB: Item,
    ): List<BalanceAgeGroupComparison> {
        val rows = voteRepository.countWinsByAgeGroup(contentSet)

        val ageGroupMap = mutableMapOf<Int, MutableMap<UUID, Long>>()
        for (row in rows) {
            val ageGroup = (row[0] as Number).toInt()
            val itemId = row[1] as UUID
            val count = row[2] as Long
            ageGroupMap.getOrPut(ageGroup) { mutableMapOf() }[itemId] = count
        }

        return ageGroupMap.toSortedMap().map { (ageGroup, counts) ->
            val total = counts.values.sum()
            val aCount = counts[itemA.itemId!!] ?: 0L
            val bCount = counts[itemB.itemId!!] ?: 0L

            BalanceAgeGroupComparison(
                ageGroup = ageGroup,
                label = formatAgeGroupLabel(ageGroup),
                itemAPercentage = if (total > 0) aCount.toDouble() / total * 100.0 else 0.0,
                itemBPercentage = if (total > 0) bCount.toDouble() / total * 100.0 else 0.0,
            )
        }
    }

    private fun extractTopPickByAgeGroup(
        rows: List<Array<Any>>,
        itemMap: Map<UUID, Item>,
    ): List<AgeGroupComparisonItem> {
        val seen = mutableSetOf<Int>()
        val result = mutableListOf<AgeGroupComparisonItem>()

        for (row in rows) {
            val ageGroup = (row[0] as Number).toInt()
            if (ageGroup in seen) continue
            seen.add(ageGroup)

            val itemId = row[1] as UUID
            val item = itemMap[itemId] ?: continue

            result.add(
                AgeGroupComparisonItem(
                    ageGroup = ageGroup,
                    label = formatAgeGroupLabel(ageGroup),
                    topPickItemId = itemId,
                    topPickText = item.text,
                ),
            )
        }

        return result.sortedBy { it.ageGroup }
    }

    private fun formatAgeGroupLabel(ageGroup: Int): String = when {
        ageGroup < 10 -> messageService.get("age_group.under10")
        ageGroup >= 60 -> messageService.get("age_group.over60")
        else -> messageService.get("age_group.template", ageGroup)
    }
}
