package com.example.pickly.report.service

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.report.domain.Report
import com.example.pickly.report.domain.ReportStatus
import com.example.pickly.report.dto.ReportRequest
import com.example.pickly.report.dto.ReportResponse
import com.example.pickly.report.repository.ReportRepository
import com.example.pickly.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class ReportService(
    private val reportRepository: ReportRepository,
    private val userRepository: UserRepository,
    private val contentSetRepository: ContentSetRepository,
) {

    companion object {
        private const val AUTO_HIDE_THRESHOLD = 5L
    }

    @Transactional
    fun report(userId: UUID, request: ReportRequest): ReportResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { BusinessException(ErrorCode.USER_NOT_FOUND) }

        val contentSet = contentSetRepository.findById(request.setId)
            .orElseThrow { BusinessException(ErrorCode.CONTENT_NOT_FOUND) }

        // 중복 신고 방지
        if (reportRepository.existsByReporterAndContentSet(user, contentSet)) {
            throw BusinessException(ErrorCode.DUPLICATE_RESOURCE)
        }

        val report = reportRepository.save(
            Report(
                reporter = user,
                contentSet = contentSet,
                reason = request.reason,
                description = request.description,
            ),
        )

        // 누적 신고 5건 이상이면 자동 숨김 처리
        val pendingCount = reportRepository.countByContentSetAndStatus(contentSet, ReportStatus.PENDING)
        if (pendingCount >= AUTO_HIDE_THRESHOLD) {
            contentSet.status = ContentStatus.REJECTED
            contentSet.rejectReason = "자동 숨김: 신고 ${pendingCount}건 누적"
        }

        return ReportResponse(
            reportId = report.reportId!!,
            message = "신고가 접수되었습니다",
        )
    }
}
