package com.example.pickly.admin.service

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.common.response.PageResponse
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.dto.ContentSetResponse
import com.example.pickly.content.repository.ContentSetRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class AdminContentService(
    private val contentSetRepository: ContentSetRepository,
) {

    @Transactional(readOnly = true)
    fun getPendingSets(page: Int, size: Int): PageResponse<ContentSetResponse> {
        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"))
        val result = contentSetRepository.findByStatus(ContentStatus.PENDING, pageable)
        return PageResponse.from(result.map { ContentSetResponse.from(it) })
    }

    @Transactional
    fun approveSet(setId: UUID) {
        val contentSet = contentSetRepository.findById(setId)
            .orElseThrow { BusinessException(ErrorCode.CONTENT_NOT_FOUND) }

        contentSet.status = ContentStatus.APPROVED
        contentSet.rejectReason = null
    }

    @Transactional
    fun rejectSet(setId: UUID, reason: String) {
        val contentSet = contentSetRepository.findById(setId)
            .orElseThrow { BusinessException(ErrorCode.CONTENT_NOT_FOUND) }

        contentSet.status = ContentStatus.REJECTED
        contentSet.rejectReason = reason
    }

    @Transactional
    fun deleteSet(setId: UUID) {
        val contentSet = contentSetRepository.findById(setId)
            .orElseThrow { BusinessException(ErrorCode.CONTENT_NOT_FOUND) }

        contentSetRepository.delete(contentSet)
    }
}
