package com.example.pickly.content.repository

import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime
import java.util.UUID

interface ContentSetRepository : JpaRepository<ContentSet, UUID> {

    fun findByCreatedByAndStatus(createdBy: UUID, status: ContentStatus, pageable: Pageable): Page<ContentSet>

    fun findByCreatedBy(createdBy: UUID, pageable: Pageable): Page<ContentSet>

    fun findByStatus(status: ContentStatus, pageable: Pageable): Page<ContentSet>

    @Query(
        """
        SELECT cs FROM ContentSet cs LEFT JOIN FETCH cs.items
        WHERE cs.setId = :id
        """,
    )
    fun findByIdWithItems(@Param("id") id: UUID): ContentSet?

    /** 오늘의 월드컵: APPROVED + 특정 타입 + 24h 이내 */
    @Query(
        """
        SELECT cs FROM ContentSet cs LEFT JOIN FETCH cs.items
        WHERE cs.status = :status AND cs.type = :type AND cs.createdAt >= :since
        ORDER BY cs.createdAt DESC
        """,
    )
    fun findFeedByStatusAndTypeAfter(
        @Param("status") status: ContentStatus,
        @Param("type") type: ContentType,
        @Param("since") since: LocalDateTime,
    ): List<ContentSet>

    /** 핫한 논쟁: APPROVED, BALANCE 우선 정렬 */
    @Query(
        """
        SELECT cs FROM ContentSet cs LEFT JOIN FETCH cs.items
        WHERE cs.status = :status
        ORDER BY CASE WHEN cs.type = :priorityType THEN 0 ELSE 1 END, cs.createdAt DESC
        """,
    )
    fun findFeedHotDebates(
        @Param("status") status: ContentStatus,
        @Param("priorityType") priorityType: ContentType,
    ): List<ContentSet>

    /** 급상승: APPROVED + 24h 이내 */
    @Query(
        """
        SELECT cs FROM ContentSet cs LEFT JOIN FETCH cs.items
        WHERE cs.status = :status AND cs.createdAt >= :since
        ORDER BY cs.createdAt DESC
        """,
    )
    fun findFeedTrending(
        @Param("status") status: ContentStatus,
        @Param("since") since: LocalDateTime,
    ): List<ContentSet>

    /** 카테고리별: APPROVED + 카테고리 필터 */
    @Query(
        """
        SELECT cs FROM ContentSet cs LEFT JOIN FETCH cs.items
        WHERE cs.status = :status AND cs.category IN :categories
        ORDER BY cs.createdAt DESC
        """,
    )
    fun findFeedByCategories(
        @Param("status") status: ContentStatus,
        @Param("categories") categories: List<String>,
    ): List<ContentSet>

    /** 비인증 폴백: APPROVED 전체 */
    @Query(
        """
        SELECT cs FROM ContentSet cs LEFT JOIN FETCH cs.items
        WHERE cs.status = :status
        ORDER BY cs.createdAt DESC
        """,
    )
    fun findFeedDefault(
        @Param("status") status: ContentStatus,
    ): List<ContentSet>

    /** Two-Query 패턴: setId 목록으로 ContentSet + items 일괄 조회 */
    @Query(
        """
        SELECT cs FROM ContentSet cs LEFT JOIN FETCH cs.items
        WHERE cs.setId IN :setIds
        """,
    )
    fun findAllBySetIdInWithItems(@Param("setIds") setIds: List<UUID>): List<ContentSet>

    /** 랭킹: APPROVED + 필터 조합 (기간/카테고리/타입) */
    @Query(
        """
        SELECT cs FROM ContentSet cs
        WHERE cs.status = :status
          AND (:since IS NULL OR cs.createdAt >= :since)
          AND (:category IS NULL OR cs.category = :category)
          AND (:type IS NULL OR cs.type = :type)
        ORDER BY cs.createdAt DESC
        """,
    )
    fun findForRanking(
        @Param("status") status: ContentStatus,
        @Param("since") since: LocalDateTime?,
        @Param("category") category: String?,
        @Param("type") type: ContentType?,
        pageable: Pageable,
    ): Page<ContentSet>
}
