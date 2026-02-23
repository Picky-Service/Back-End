package com.example.pickly.admin.service

import com.example.pickly.admin.dto.AdminReportResponse
import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.common.response.PageResponse
import com.example.pickly.report.domain.Report
import com.example.pickly.report.domain.ReportStatus
import com.example.pickly.report.repository.ReportRepository
import com.example.pickly.user.repository.UserRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class AdminReportService(
    private val reportRepository: ReportRepository,
    private val userRepository: UserRepository,
) {

    @Transactional(readOnly = true)
    fun getPendingReports(page: Int, size: Int): PageResponse<AdminReportResponse> {
        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"))
        val result = reportRepository.findByStatus(ReportStatus.PENDING, pageable)
        return PageResponse.from(result.map { it.toResponse() })
    }

    @Transactional
    fun handleReport(reportId: UUID, action: String) {
        val report = reportRepository.findById(reportId)
            .orElseThrow { BusinessException(ErrorCode.REPORT_NOT_FOUND) }

        report.status = when (action.uppercase()) {
            "RESOLVE" -> ReportStatus.RESOLVED
            "DISMISS" -> ReportStatus.DISMISSED
            else -> throw BusinessException(ErrorCode.INVALID_ACTION)
        }
    }

    @Transactional
    fun banUser(userId: UUID) {
        val user = userRepository.findById(userId)
            .orElseThrow { BusinessException(ErrorCode.USER_NOT_FOUND) }

        user.banned = true
    }

    private fun Report.toResponse(): AdminReportResponse = AdminReportResponse(
        reportId = this.reportId!!,
        reason = this.reason,
        description = this.description,
        status = this.status,
        setId = this.contentSet.setId!!,
        reporterId = this.reporter.userId!!,
        createdAt = this.createdAt,
    )
}
