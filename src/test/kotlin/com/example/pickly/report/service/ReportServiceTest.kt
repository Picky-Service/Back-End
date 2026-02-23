package com.example.pickly.report.service

import com.example.pickly.common.domain.SpiceLevel
import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.report.domain.Report
import com.example.pickly.report.domain.ReportReason
import com.example.pickly.report.domain.ReportStatus
import com.example.pickly.report.dto.ReportRequest
import com.example.pickly.report.repository.ReportRepository
import com.example.pickly.user.domain.User
import com.example.pickly.user.repository.UserRepository
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import java.util.Optional
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@ExtendWith(MockKExtension::class)
class ReportServiceTest {

    @MockK
    lateinit var reportRepository: ReportRepository

    @MockK
    lateinit var userRepository: UserRepository

    @MockK
    lateinit var contentSetRepository: ContentSetRepository

    @InjectMockKs
    lateinit var reportService: ReportService

    private val testUserId = UUID.randomUUID()
    private val testSetId = UUID.randomUUID()
    private val testReportId = UUID.randomUUID()

    private fun createTestUser(userId: UUID = testUserId): User {
        val user = User(
            provider = "google",
            providerId = "google-sub-123",
            email = "test@test.com",
            nickname = "tester",
        )
        val field = User::class.java.getDeclaredField("userId")
        field.isAccessible = true
        field.set(user, userId)
        return user
    }

    private fun createTestContentSet(
        setId: UUID = testSetId,
        status: ContentStatus = ContentStatus.APPROVED,
    ): ContentSet {
        val contentSet = ContentSet(
            type = ContentType.BALANCE,
            title = "Test Set",
            category = "entertainment",
            spiceLevel = SpiceLevel.MILD,
            language = "ko",
            status = status,
            createdBy = UUID.randomUUID(),
        )
        val setIdField = ContentSet::class.java.getDeclaredField("setId")
        setIdField.isAccessible = true
        setIdField.set(contentSet, setId)
        return contentSet
    }

    private fun createReportRequest(): ReportRequest {
        return ReportRequest(
            setId = testSetId,
            reason = ReportReason.HATE,
            description = "Hateful content",
        )
    }

    @Test
    fun `신고 성공`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet()
        val request = createReportRequest()

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findById(testSetId) } returns Optional.of(contentSet)
        every { reportRepository.existsByReporterAndContentSet(user, contentSet) } returns false
        every { reportRepository.save(any<Report>()) } answers {
            val report = firstArg<Report>()
            val reportIdField = Report::class.java.getDeclaredField("reportId")
            reportIdField.isAccessible = true
            reportIdField.set(report, testReportId)
            report
        }
        every { reportRepository.countByContentSetAndStatus(contentSet, ReportStatus.PENDING) } returns 1L

        // when
        val result = reportService.report(testUserId, request)

        // then
        assertNotNull(result)
        assertEquals(testReportId, result.reportId)
        assertEquals("신고가 접수되었습니다", result.message)
    }

    @Test
    fun `중복 신고 거부`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet()
        val request = createReportRequest()

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findById(testSetId) } returns Optional.of(contentSet)
        every { reportRepository.existsByReporterAndContentSet(user, contentSet) } returns true

        // when & then
        val ex = assertThrows<BusinessException> {
            reportService.report(testUserId, request)
        }
        assertEquals(ErrorCode.DUPLICATE_RESOURCE, ex.errorCode)
    }

    @Test
    fun `5건 누적 시 자동 비공개`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet()
        val request = createReportRequest()

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findById(testSetId) } returns Optional.of(contentSet)
        every { reportRepository.existsByReporterAndContentSet(user, contentSet) } returns false
        every { reportRepository.save(any<Report>()) } answers {
            val report = firstArg<Report>()
            val reportIdField = Report::class.java.getDeclaredField("reportId")
            reportIdField.isAccessible = true
            reportIdField.set(report, testReportId)
            report
        }
        // 5 pending reports now
        every { reportRepository.countByContentSetAndStatus(contentSet, ReportStatus.PENDING) } returns 5L

        // when
        reportService.report(testUserId, request)

        // then
        assertEquals(ContentStatus.REJECTED, contentSet.status)
        assertEquals("자동 숨김: 신고 5건 누적", contentSet.rejectReason)
    }

    @Test
    fun `4건에서는 자동 비공개 안함`() {
        // given
        val user = createTestUser()
        val contentSet = createTestContentSet()
        val request = createReportRequest()

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findById(testSetId) } returns Optional.of(contentSet)
        every { reportRepository.existsByReporterAndContentSet(user, contentSet) } returns false
        every { reportRepository.save(any<Report>()) } answers {
            val report = firstArg<Report>()
            val reportIdField = Report::class.java.getDeclaredField("reportId")
            reportIdField.isAccessible = true
            reportIdField.set(report, testReportId)
            report
        }
        // Only 4 pending reports
        every { reportRepository.countByContentSetAndStatus(contentSet, ReportStatus.PENDING) } returns 4L

        // when
        reportService.report(testUserId, request)

        // then: status unchanged
        assertEquals(ContentStatus.APPROVED, contentSet.status)
    }

    @Test
    fun `사용자 없음`() {
        // given
        val request = createReportRequest()

        every { userRepository.findById(testUserId) } returns Optional.empty()

        // when & then
        val ex = assertThrows<BusinessException> {
            reportService.report(testUserId, request)
        }
        assertEquals(ErrorCode.USER_NOT_FOUND, ex.errorCode)
    }

    @Test
    fun `콘텐츠 없음`() {
        // given
        val user = createTestUser()
        val request = createReportRequest()

        every { userRepository.findById(testUserId) } returns Optional.of(user)
        every { contentSetRepository.findById(testSetId) } returns Optional.empty()

        // when & then
        val ex = assertThrows<BusinessException> {
            reportService.report(testUserId, request)
        }
        assertEquals(ErrorCode.CONTENT_NOT_FOUND, ex.errorCode)
    }
}
