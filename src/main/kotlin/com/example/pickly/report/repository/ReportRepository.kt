package com.example.pickly.report.repository

import com.example.pickly.content.domain.ContentSet
import com.example.pickly.report.domain.Report
import com.example.pickly.report.domain.ReportStatus
import com.example.pickly.user.domain.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ReportRepository : JpaRepository<Report, UUID> {

    fun existsByReporterAndContentSet(reporter: User, contentSet: ContentSet): Boolean

    fun countByContentSetAndStatus(contentSet: ContentSet, status: ReportStatus): Long

    fun findByStatus(status: ReportStatus, pageable: Pageable): Page<Report>
}
