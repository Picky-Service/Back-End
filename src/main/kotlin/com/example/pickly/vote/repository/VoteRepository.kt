package com.example.pickly.vote.repository

import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.Item
import com.example.pickly.user.domain.User
import com.example.pickly.vote.domain.Vote
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface VoteRepository : JpaRepository<Vote, UUID> {

    fun existsByUserAndContentSetAndRoundAndMatchNumber(
        user: User,
        contentSet: ContentSet,
        round: Int?,
        matchNumber: Int?,
    ): Boolean

    fun existsByUserAndContentSet(user: User, contentSet: ContentSet): Boolean

    fun findByUserAndContentSet(user: User, contentSet: ContentSet): List<Vote>

    fun findByContentSet(contentSet: ContentSet): List<Vote>

    fun countByContentSet(contentSet: ContentSet): Long

    @Query(
        """
        SELECT COUNT(v) FROM Vote v
        WHERE v.contentSet = :contentSet AND v.winnerItem = :item
        """,
    )
    fun countByContentSetAndWinnerItem(
        @Param("contentSet") contentSet: ContentSet,
        @Param("item") item: Item,
    ): Long

    /** 아이템별 승리 횟수 집계: [itemId, winCount] */
    @Query(
        """
        SELECT v.winnerItem.itemId, COUNT(v)
        FROM Vote v
        WHERE v.contentSet = :contentSet
        GROUP BY v.winnerItem.itemId
        """,
    )
    fun countWinsByItem(@Param("contentSet") contentSet: ContentSet): List<Array<Any>>

    /** 특정 라운드의 국가별 승리 아이템 집계: [country, itemId, count] */
    @Query(
        """
        SELECT v.user.country, v.winnerItem.itemId, COUNT(v) as cnt
        FROM Vote v
        WHERE v.contentSet = :contentSet AND v.round = :round
        GROUP BY v.user.country, v.winnerItem.itemId
        ORDER BY v.user.country, cnt DESC
        """,
    )
    fun countWinsByCountryAndRound(
        @Param("contentSet") contentSet: ContentSet,
        @Param("round") round: Int,
    ): List<Array<Any>>

    /** 국가별 승리 아이템 집계 (밸런스용): [country, itemId, count] */
    @Query(
        """
        SELECT v.user.country, v.winnerItem.itemId, COUNT(v) as cnt
        FROM Vote v
        WHERE v.contentSet = :contentSet
        GROUP BY v.user.country, v.winnerItem.itemId
        ORDER BY v.user.country, cnt DESC
        """,
    )
    fun countWinsByCountry(@Param("contentSet") contentSet: ContentSet): List<Array<Any>>

    /** 성별별 승리 아이템 집계 (특정 라운드): [gender, itemId, count] */
    @Query(
        """
        SELECT v.user.gender, v.winnerItem.itemId, COUNT(v) as cnt
        FROM Vote v
        WHERE v.contentSet = :contentSet AND v.round = :round AND v.user.gender IS NOT NULL
        GROUP BY v.user.gender, v.winnerItem.itemId
        ORDER BY v.user.gender, cnt DESC
        """,
    )
    fun countWinsByGenderAndRound(
        @Param("contentSet") contentSet: ContentSet,
        @Param("round") round: Int,
    ): List<Array<Any>>

    /** 성별별 승리 아이템 집계 (밸런스용): [gender, itemId, count] */
    @Query(
        """
        SELECT v.user.gender, v.winnerItem.itemId, COUNT(v) as cnt
        FROM Vote v
        WHERE v.contentSet = :contentSet AND v.user.gender IS NOT NULL
        GROUP BY v.user.gender, v.winnerItem.itemId
        ORDER BY v.user.gender, cnt DESC
        """,
    )
    fun countWinsByGender(@Param("contentSet") contentSet: ContentSet): List<Array<Any>>

    /** 연령대별 승리 아이템 집계 (특정 라운드): [ageGroup, itemId, count] */
    @Query(
        """
        SELECT FLOOR((YEAR(CURRENT_DATE) - v.user.birthYear) / 10) * 10,
               v.winnerItem.itemId, COUNT(v) as cnt
        FROM Vote v
        WHERE v.contentSet = :contentSet AND v.round = :round AND v.user.birthYear IS NOT NULL
        GROUP BY FLOOR((YEAR(CURRENT_DATE) - v.user.birthYear) / 10) * 10, v.winnerItem.itemId
        ORDER BY FLOOR((YEAR(CURRENT_DATE) - v.user.birthYear) / 10) * 10, cnt DESC
        """,
    )
    fun countWinsByAgeGroupAndRound(
        @Param("contentSet") contentSet: ContentSet,
        @Param("round") round: Int,
    ): List<Array<Any>>

    /** 연령대별 승리 아이템 집계 (밸런스용): [ageGroup, itemId, count] */
    @Query(
        """
        SELECT FLOOR((YEAR(CURRENT_DATE) - v.user.birthYear) / 10) * 10,
               v.winnerItem.itemId, COUNT(v) as cnt
        FROM Vote v
        WHERE v.contentSet = :contentSet AND v.user.birthYear IS NOT NULL
        GROUP BY FLOOR((YEAR(CURRENT_DATE) - v.user.birthYear) / 10) * 10, v.winnerItem.itemId
        ORDER BY FLOOR((YEAR(CURRENT_DATE) - v.user.birthYear) / 10) * 10, cnt DESC
        """,
    )
    fun countWinsByAgeGroup(@Param("contentSet") contentSet: ContentSet): List<Array<Any>>
}
