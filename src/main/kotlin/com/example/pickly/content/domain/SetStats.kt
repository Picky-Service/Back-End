package com.example.pickly.content.domain

import com.example.pickly.common.domain.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.util.UUID

@Entity
@Table(
    name = "set_stats",
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["set_id", "item_id"]),
    ],
)
class SetStats(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", columnDefinition = "BINARY(16)")
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "set_id", nullable = false)
    val contentSet: ContentSet,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    val item: Item,

    @Column(name = "win_count", nullable = false)
    var winCount: Long = 0,

    @Column(name = "total_matchups", nullable = false)
    var totalMatchups: Long = 0,

    @Column(name = "controversy_score", nullable = false)
    var controversyScore: Double = 0.0,

    @Column(name = "share_count", nullable = false)
    var shareCount: Long = 0,

    @Column(name = "completion_count", nullable = false)
    var completionCount: Long = 0,
) : BaseEntity()
