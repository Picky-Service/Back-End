package com.example.pickly.content.repository

import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.domain.Item
import com.example.pickly.content.domain.SetStats
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime
import java.util.UUID

interface SetScoreProjection {
    fun getSetId(): UUID
    fun getTotalMatchups(): Long
    fun getAvgControversy(): Double
    fun getCompletionCount(): Long
    fun getShareCount(): Long
}

interface SetStatsRepository : JpaRepository<SetStats, UUID> {

    fun findByContentSet(contentSet: ContentSet): List<SetStats>

    fun findByContentSetAndItem(contentSet: ContentSet, item: Item): SetStats?

    fun findByContentSet_SetId(setId: UUID): List<SetStats>

    @Query(
        """
        SELECT ss FROM SetStats ss
        JOIN FETCH ss.item
        WHERE ss.contentSet.setId = :setId
        """,
    )
    fun findBySetIdWithItem(@Param("setId") setId: UUID): List<SetStats>

    /** controversy_score DESC 기준 랭킹 조회 */
    @Query(
        """
        SELECT ss FROM SetStats ss
        WHERE ss.contentSet.setId = :setId
        ORDER BY ss.controversyScore DESC, ss.completionCount DESC
        """,
    )
    fun findRankingBySetId(@Param("setId") setId: UUID): List<SetStats>

    // --- Feed/Ranking aggregate queries (Two-Query pattern) ---

    /** 인기순: MAX(totalMatchups) DESC */
    @Query(
        """
        SELECT ss.contentSet.setId
        FROM SetStats ss
        WHERE ss.contentSet.status = :status
          AND (:since IS NULL OR ss.contentSet.createdAt >= :since)
          AND (:category IS NULL OR ss.contentSet.category = :category)
          AND (:type IS NULL OR ss.contentSet.type = :type)
        GROUP BY ss.contentSet.setId
        ORDER BY MAX(ss.totalMatchups) DESC
        """,
    )
    fun findSetIdsByPopularity(
        @Param("status") status: ContentStatus,
        @Param("since") since: LocalDateTime?,
        @Param("category") category: String?,
        @Param("type") type: ContentType?,
        pageable: Pageable,
    ): List<UUID>

    /** 논쟁순: AVG(controversyScore) DESC */
    @Query(
        """
        SELECT ss.contentSet.setId
        FROM SetStats ss
        WHERE ss.contentSet.status = :status
          AND (:since IS NULL OR ss.contentSet.createdAt >= :since)
          AND (:category IS NULL OR ss.contentSet.category = :category)
          AND (:type IS NULL OR ss.contentSet.type = :type)
        GROUP BY ss.contentSet.setId
        ORDER BY AVG(ss.controversyScore) DESC
        """,
    )
    fun findSetIdsByControversy(
        @Param("status") status: ContentStatus,
        @Param("since") since: LocalDateTime?,
        @Param("category") category: String?,
        @Param("type") type: ContentType?,
        pageable: Pageable,
    ): List<UUID>

    /** 트렌딩: since 이후 생성 + MAX(totalMatchups) DESC */
    @Query(
        """
        SELECT ss.contentSet.setId
        FROM SetStats ss
        WHERE ss.contentSet.status = :status
          AND ss.contentSet.createdAt >= :since
          AND (:category IS NULL OR ss.contentSet.category = :category)
          AND (:type IS NULL OR ss.contentSet.type = :type)
        GROUP BY ss.contentSet.setId
        ORDER BY MAX(ss.totalMatchups) DESC
        """,
    )
    fun findSetIdsTrending(
        @Param("status") status: ContentStatus,
        @Param("since") since: LocalDateTime,
        @Param("category") category: String?,
        @Param("type") type: ContentType?,
        pageable: Pageable,
    ): List<UUID>

    /** 완주율순: MAX(completionCount) DESC */
    @Query(
        """
        SELECT ss.contentSet.setId
        FROM SetStats ss
        WHERE ss.contentSet.status = :status
          AND (:since IS NULL OR ss.contentSet.createdAt >= :since)
          AND (:category IS NULL OR ss.contentSet.category = :category)
          AND (:type IS NULL OR ss.contentSet.type = :type)
        GROUP BY ss.contentSet.setId
        ORDER BY MAX(ss.completionCount) DESC
        """,
    )
    fun findSetIdsByCompletion(
        @Param("status") status: ContentStatus,
        @Param("since") since: LocalDateTime?,
        @Param("category") category: String?,
        @Param("type") type: ContentType?,
        pageable: Pageable,
    ): List<UUID>

    /** 오늘의 월드컵: WORLDCUP + 24h + (totalMatchups*0.7 + completionCount*0.3) DESC */
    @Query(
        """
        SELECT ss.contentSet.setId
        FROM SetStats ss
        WHERE ss.contentSet.status = :status
          AND ss.contentSet.type = :type
          AND ss.contentSet.createdAt >= :since
        GROUP BY ss.contentSet.setId
        ORDER BY (MAX(ss.totalMatchups) * 0.7 + MAX(ss.completionCount) * 0.3) DESC
        """,
    )
    fun findSetIdsTodaysWorldcup(
        @Param("status") status: ContentStatus,
        @Param("type") type: ContentType,
        @Param("since") since: LocalDateTime,
        pageable: Pageable,
    ): List<UUID>

    /** 카테고리별: 카테고리 필터 + (totalMatchups*0.6 + controversyScore*1000*0.4) DESC */
    @Query(
        """
        SELECT ss.contentSet.setId
        FROM SetStats ss
        WHERE ss.contentSet.status = :status
          AND ss.contentSet.category IN :categories
        GROUP BY ss.contentSet.setId
        ORDER BY (MAX(ss.totalMatchups) * 0.6 + AVG(ss.controversyScore) * 1000 * 0.4) DESC
        """,
    )
    fun findSetIdsByCategory(
        @Param("status") status: ContentStatus,
        @Param("categories") categories: List<String>,
        pageable: Pageable,
    ): List<UUID>

    /** SetStats가 있는 세트 수 카운트 (페이지네이션 totalPages 계산용) */
    @Query(
        """
        SELECT COUNT(DISTINCT ss.contentSet.setId)
        FROM SetStats ss
        WHERE ss.contentSet.status = :status
          AND (:since IS NULL OR ss.contentSet.createdAt >= :since)
          AND (:category IS NULL OR ss.contentSet.category = :category)
          AND (:type IS NULL OR ss.contentSet.type = :type)
        """,
    )
    fun countDistinctSets(
        @Param("status") status: ContentStatus,
        @Param("since") since: LocalDateTime?,
        @Param("category") category: String?,
        @Param("type") type: ContentType?,
    ): Long

    /** 배치 스탯 조회 (setId 목록 → SetScoreProjection) */
    @Query(
        """
        SELECT ss.contentSet.setId as setId,
               MAX(ss.totalMatchups) as totalMatchups,
               AVG(ss.controversyScore) as avgControversy,
               MAX(ss.completionCount) as completionCount,
               MAX(ss.shareCount) as shareCount
        FROM SetStats ss
        WHERE ss.contentSet.setId IN :setIds
        GROUP BY ss.contentSet.setId
        """,
    )
    fun findSetScoresBySetIds(@Param("setIds") setIds: List<UUID>): List<SetScoreProjection>
}
