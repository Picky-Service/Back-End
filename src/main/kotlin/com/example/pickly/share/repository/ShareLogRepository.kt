package com.example.pickly.share.repository

import com.example.pickly.content.domain.ContentSet
import com.example.pickly.share.domain.ShareLog
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ShareLogRepository : JpaRepository<ShareLog, UUID> {

    fun findByShareCode(shareCode: String): ShareLog?

    fun countByContentSet(contentSet: ContentSet): Long
}
