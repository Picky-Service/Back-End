package com.example.pickly.vote.domain

import com.example.pickly.common.domain.BaseEntity
import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.Item
import com.example.pickly.user.domain.User
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.util.UUID

@Entity
@Table(
    name = "votes",
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["user_id", "set_id", "round", "match_number"]),
    ],
    indexes = [
        Index(name = "idx_votes_user_set_round", columnList = "user_id, set_id, round"),
        Index(name = "idx_votes_set_winner", columnList = "set_id, winner_item_id"),
    ],
)
class Vote(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "vote_id", columnDefinition = "BINARY(16)")
    val voteId: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "set_id", nullable = false)
    val contentSet: ContentSet,

    @Column(name = "round")
    val round: Int? = null,

    @Column(name = "match_number")
    val matchNumber: Int? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_item_id", nullable = false)
    val winnerItem: Item,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loser_item_id", nullable = false)
    val loserItem: Item,
) : BaseEntity()
