package com.example.pickly.user.service

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.user.domain.User
import com.example.pickly.user.dto.UpdateProfileRequest
import com.example.pickly.user.dto.UserProfileResponse
import com.example.pickly.user.repository.UserRepository
import tools.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID

@Service
class UserService(
    private val userRepository: UserRepository,
    private val objectMapper: ObjectMapper,
) {

    @Transactional(readOnly = true)
    fun getMyProfile(userId: UUID): UserProfileResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { BusinessException(ErrorCode.USER_NOT_FOUND) }

        return buildProfileResponse(user)
    }

    @Transactional
    fun updateMyProfile(userId: UUID, request: UpdateProfileRequest): UserProfileResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { BusinessException(ErrorCode.USER_NOT_FOUND) }

        request.nickname?.let { user.nickname = it }
        request.profileImageUrl?.let { user.profileImageUrl = it }
        request.language?.let { user.language = it }
        request.country?.let { user.country = it }
        request.birthYear?.let { user.birthYear = it }
        request.gender?.let { user.gender = it }
        request.interests?.let { user.interests = objectMapper.writeValueAsString(it) }
        request.spiceLevel?.let { user.spiceLevel = it }

        // interests + spice_level 모두 설정 시 온보딩 자동 완료
        if (user.interests != null && user.spiceLevel != null) {
            user.onboardingCompleted = true
        }

        return buildProfileResponse(user)
    }

    private fun buildProfileResponse(user: User): UserProfileResponse {
        val todayUtc = LocalDate.now(ZoneOffset.UTC)
        val yesterday = todayUtc.minusDays(1)

        // 스트릭 계산: last_active_date가 오늘 또는 어제면 유지, 아니면 0
        val streakCount = when (user.lastActiveDate) {
            todayUtc -> user.streakCount
            yesterday -> user.streakCount
            else -> 0
        }

        // 일일 생성 제한 계산
        val createdToday = user.lastCreateDate == todayUtc
        val dailyCreateRemaining = if (createdToday) 0 else 1
        val nextCreateResetTime = todayUtc.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC)

        return UserProfileResponse.from(
            user = user,
            streakCount = streakCount,
            dailyCreateRemaining = dailyCreateRemaining,
            nextCreateResetTime = nextCreateResetTime,
        )
    }
}
