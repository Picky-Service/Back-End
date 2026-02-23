# PICKLY — Phase 1 MVP 구현 TODO

> PRD v1.1 기준 | Backend (Spring Boot 4 + Kotlin) 중심
> 유즈케이스(UC) 단위로 구성 | `[x]` 완료 / `[ ]` 미완료

---

## UC-0. 프로젝트 기반 설정

> 모든 유즈케이스의 전제 조건이 되는 공통 인프라

### 0.1 패키지 구조
- [x] `domain / repository / service / controller` 패키지 생성
- [x] `dto.request / dto.response` 패키지 생성
- [x] `config / common.exception / common.response` 패키지 생성

### 0.2 의존성 (build.gradle.kts)
- [x] spring-boot-starter-data-redis, validation 추가
- [x] JWT (jjwt-api / jjwt-impl / jjwt-jackson) 추가
- [x] Google API Client 추가
- [x] H2 (테스트), MockK + SpringMockK (테스트 모킹) 추가

### 0.3 application.yaml
- [x] MySQL 데이터소스, JPA, Redis, 서버 포트 설정
- [x] JWT secret / 만료시간, Google Client ID 설정
- [x] 프로필 분리 (local / dev / prod)
- [x] 로깅 레벨 설정

### 0.4 공통 응답 & 예외
- [x] `ApiResponse<T>` (success, data, code, message, timestamp)
- [x] `PageResponse<T>` (content, page, size, totalElements, totalPages)
- [x] `ErrorCode` enum (HTTP status + code + message 중앙 관리)
- [x] `BusinessException` (ErrorCode 기반)
- [x] `GlobalExceptionHandler` (@RestControllerAdvice)

### 0.5 CORS
- [x] CorsConfig (localhost:3000, localhost:5173, Vercel 도메인 허용)

### 0.6 공통 도메인 인프라
- [x] `BaseEntity` (@MappedSuperclass — createdAt, updatedAt)
- [x] `@EnableJpaAuditing` 활성화 (JpaConfig)
- [x] 공통 Enum 정의:
  - [x] `ContentType` (WORLDCUP, BALANCE, RANKING)
  - [x] `SpiceLevel` (MILD, MEDIUM, HOT)
  - [x] `ContentStatus` (PENDING, APPROVED, REJECTED)
  - [x] `ReportReason` (HATE, HARASSMENT, SEXUAL, VIOLENCE, POLITICAL, COPYRIGHT, IMPERSONATION, PRIVACY)
  - [x] `ReportStatus` (PENDING, RESOLVED, DISMISSED)
  - [x] `UserRole` (USER, ADMIN)

### 0.7 Redis 설정
- [x] `RedisConfig` (LettuceConnectionFactory, RedisTemplate, StringRedisTemplate)
- [x] `RedisService` 유틸 (increment, get, set+TTL, 투표/공유 헬퍼 — UUID + Long 오버로드)
- [x] Redis 키 전략 문서화:
  - [x] `refresh:token:{refreshToken}` = userId (TTL 30일)
  - [x] `vote:count:{setId}:{itemId}` / `vote:total:{setId}` / `vote:completion:{setId}`
  - [x] `share:count:{setId}`
  - [x] `ranking:{period}:{sortBy}:{category}` (TTL 5분)
  - [x] `feed:{section}` (TTL 5분)

---

## UC-1. Google 소셜 로그인 & 회원가입

> **사용자 스토리**: 사용자가 Google 계정으로 로그인/회원가입하고, Access Token + Refresh Token을 발급받는다.
> **의존**: UC-0

### 1.1 User 엔티티
- [x] `user_id` (UUID PK)
- [x] `provider` / `provider_id` (Google sub) — Unique(provider, provider_id)
- [x] `email` (unique, not null)
- [x] `nickname`, `profile_image_url` (nullable)
- [x] `language` (default "ko"), `country` (nullable)
- [x] `interests` (JSON/@ElementCollection, 카테고리 1~3개)
- [x] `spice_level` (SpiceLevel enum, nullable)
- [x] `onboarding_completed` (Boolean, default false)
- [x] `daily_create_count` (Int, default 0), `last_create_date` (LocalDate, nullable)
- [x] `streak_count` (Int, default 0), `last_active_date` (LocalDate, nullable)
- [x] `role` (UserRole, default USER), `banned` (Boolean, default false)
- [x] BaseEntity 상속, `@Table(name = "users")`

### 1.2 UserRepository
- [x] `findByProviderAndProviderId(provider, providerId): User?`
- [x] `findByEmail(email): User?`
- [x] `existsByEmail(email): Boolean`

### 1.3 Google ID Token 검증
- [x] `GoogleTokenVerifier` 클래스 생성
- [x] `GoogleIdTokenVerifier`로 서명/audience/만료 검증
- [x] Payload에서 sub, email, name, picture 추출
- [x] 검증 실패 시 BusinessException(INVALID_TOKEN)

### 1.4 JWT Access Token 관리
- [x] `JwtTokenProvider` 클래스 생성
- [x] `generateAccessToken(userId, role)` — claims: sub, role, iat, exp(1h), HS256
- [x] `validateAccessToken(token): Boolean`
- [x] `getUserIdFromToken(token): UUID` / `getRoleFromToken(token): String`
- [x] 만료 vs 무효 토큰 구분 (TOKEN_EXPIRED / INVALID_TOKEN)

### 1.5 Refresh Token 관리 (Redis)
- [x] `RefreshTokenService` 클래스 생성
- [x] `generate(): String` — UUID v4 Opaque 토큰
- [x] `save(refreshToken, userId)` — Redis `refresh:token:{refreshToken}` = userId, TTL 30일
- [x] `getUserId(refreshToken): UUID?` — 역조회
- [x] `delete(refreshToken)` — 로그아웃 시 삭제
- [x] `rotate(oldToken, userId): String` — 기존 삭제 + 신규 발급

### 1.6 인증 필터 & Security 설정
- [x] `UserPrincipal` data class (userId, role)
- [x] `JwtAuthenticationFilter` (OncePerRequestFilter)
  - [x] Authorization 헤더 `Bearer {token}` 추출
  - [x] 유효 → SecurityContext에 Authentication 설정
  - [x] 없거나 무효 → 인증 없이 통과 (Optional 인증 대응)
  - [x] 만료 → 401 응답
- [x] `SecurityConfig` (SecurityFilterChain Bean)
  - [x] CSRF 비활성화, 세션 STATELESS
  - [x] 인증 불필요: `/auth/google`, `/auth/refresh`, `/feed`, `/rankings`, `/share/**`, `/sets/{id}` (GET)
  - [x] 인증 필요: `/auth/logout`, `/users/me`, `/votes`, `/sets`, `/sets/my`, `/reports`
  - [x] 운영자 전용: `/admin/**` (ADMIN role)
  - [x] AuthenticationEntryPoint (401 JSON), AccessDeniedHandler (403 JSON)

### 1.7 API 엔드포인트

#### `POST /api/v1/auth/google` — Google 로그인
- [x] Request: `{ id_token }`
- [x] AuthService.googleLogin(idToken):
  - [x] Google 토큰 검증 → sub, email, name, picture 추출
  - [x] User 조회 (provider + provider_id) → 없으면 신규 생성
  - [x] Access Token + Refresh Token 발급
- [x] Response: `{ access_token, refresh_token, token_type, expires_in, user, is_new_user }`

#### `POST /api/v1/auth/refresh` — 토큰 재발급
- [x] Request: `{ refresh_token }`
- [x] AuthService.refresh(refreshToken):
  - [x] Redis에서 userId 역조회 → 실패 시 UNAUTHORIZED
  - [x] User 조회 (탈퇴/정지 확인)
  - [x] Refresh Token Rotation (기존 삭제 + 신규 발급)
- [x] Response: `{ access_token, refresh_token, ... }`

#### `DELETE /api/v1/auth/logout` — 로그아웃
- [x] 인증 필요
- [x] AuthService.logout(refreshToken): Redis에서 삭제
- [x] 204 No Content (멱등성 보장)

---

## UC-2. 온보딩 & 프로필 관리

> **사용자 스토리**: 신규 사용자가 관심사와 자극도를 설정하고, 자신의 프로필을 조회/수정한다.
> **의존**: UC-1

### 2.1 현재 사용자 조회 유틸
- [x] `@CurrentUser` 커스텀 어노테이션
- [x] `CurrentUserResolver` (HandlerMethodArgumentResolver)
  - [x] SecurityContext → UserPrincipal → userId로 User 조회
- [x] `@CurrentUser(required = false)` — 비인증 허용 (Optional 인증 API)

### 2.2 API 엔드포인트

#### `GET /api/v1/users/me` — 내 프로필 조회
- [x] 인증 필요
- [x] UserService.getMyProfile(userId):
  - [x] UTC 기준 오늘 생성 여부 → daily_create_remaining (1 or 0)
  - [x] 다음 리셋 시간 (UTC 자정)
  - [x] 스트릭: last_active_date 기반 streak_count 계산
- [x] Response: `{ user_id, email, nickname, profile_image_url, language, country, interests[], spice_level, onboarding_completed, streak_count, daily_create_remaining, next_create_reset_time }`

#### `PATCH /api/v1/users/me` — 프로필 수정 (온보딩 포함)
- [x] 인증 필요
- [x] Request: `{ nickname(2~20자), language, country, interests[](1~3개), spice_level }`
- [x] UserService.updateProfile(userId, request):
  - [x] null 필드는 기존 값 유지 (부분 업데이트)
  - [x] interests + spice_level 모두 설정 → onboarding_completed = true
- [x] Response: 업데이트된 전체 프로필

---

## UC-3. UGC 콘텐츠 생성

> **사용자 스토리**: 사용자가 월드컵/밸런스/랭킹 콘텐츠를 만든다. 하루 1회 제한, 금칙어 자동 필터 적용.
> **의존**: UC-1

### 3.1 도메인 모델

#### ContentSet 엔티티
- [x] `set_id` (UUID PK) — 프로젝트 전체 UUID 컨벤션 유지
- [x] `type` (ContentType enum), `title` (max 100자), `category`, `spice_level`, `language`
- [x] `status` (ContentStatus, default PENDING), `reject_reason` (nullable)
- [x] `created_by` (UUID FK)
- [x] `items` (@OneToMany, cascade ALL, orphanRemoval)
- [x] BaseEntity 상속, `@Table(name = "content_set")`
- [x] @Index: (status, created_at), (type, status), (created_by)

#### Item 엔티티
- [x] `item_id` (UUID PK)
- [x] `content_set` (@ManyToOne LAZY → ContentSet)
- [x] `text` (max 200자), `image_url` (nullable), `position` (Int)
- [x] BaseEntity 상속, `@Table(name = "item")`

### 3.2 Repository
- [x] `ContentSetRepository`: findByCreatedBy, findByCreatedByAndStatus, findByStatus, findByIdWithItems
- [x] `ItemRepository`: JpaRepository

### 3.3 금칙어 자동 필터
- [x] `ContentFilterService` 클래스 생성
- [x] 금칙어 목록 관리 (인메모리 + Admin API로 런타임 관리)
- [x] `containsBannedWord(text): Boolean`
- [x] title + 모든 item.text 자동 검사 → 발견 시 BusinessException(CONTENT_REJECTED)

### 3.4 API 엔드포인트

#### `POST /api/v1/sets` — 콘텐츠 생성 (하루 1회)
- [x] 인증 필요
- [x] Request: `{ type, title(2~100자), category, spice_level, language, items[]{text, image_url, position} }`
- [x] ContentSetService.createSet(userId, request):
  - [x] **하루 1회 검증**: last_create_date가 오늘(UTC)이면 → DAILY_LIMIT_EXCEEDED
  - [x] **아이템 수 검증**: WORLDCUP=16개, BALANCE=2개, RANKING=5~10개
  - [x] **금칙어 필터**: title + items.text 검사
  - [x] ContentSet + Items 저장 (status=PENDING), daily_create_count 업데이트
- [x] Response: `{ set_id, title, type, status, created_at }`

#### `GET /api/v1/sets/{id}` — 콘텐츠 상세 조회
- [x] APPROVED만 일반 노출, 자신의 콘텐츠는 PENDING/REJECTED도 조회 가능
- [x] Response: `{ set_id, type, title, category, items[], stats, created_at }`

#### `DELETE /api/v1/sets/{id}` — 콘텐츠 삭제
- [x] 자신이 만든 콘텐츠만 삭제 가능
- [x] Hard delete 적용

---

## UC-4. 홈 피드 탐색

> **사용자 스토리**: 사용자가 홈에서 오늘의 월드컵, 핫한 논쟁, 급상승, 카테고리별 콘텐츠를 탐색한다.
> **의존**: UC-0, UC-3 (ContentSet)

### 4.1 SetStats 엔티티 (피드 정렬에 필요)
- [x] `id` (UUID PK), `content_set` → ContentSet, `item` → Item
- [x] `win_count`, `total_matchups`, `controversy_score`, `share_count`, `completion_count`
- [x] `updated_at`, `@Table(name = "set_stats")`
- [x] Unique: (content_set_id, item_id)

### 4.2 SetStatsRepository
- [x] findByContentSet, findByContentSetAndItem
- [x] findByContentSet_SetId (setId 기반 조회)

### 4.3 API 엔드포인트

#### `GET /api/v1/feed` — 홈 피드 조회
- [x] 인증 Optional
- [x] FeedService — 섹션별 구현:
  - [x] **오늘의 월드컵**: 24h APPROVED WORLDCUP, createdAt DESC 상위 10개 (MVP: 추후 스코어링 교체)
  - [x] **핫한 논쟁**: BALANCE 우선 정렬, createdAt DESC 상위 10개 (MVP: controversy_score 추후 적용)
  - [x] **급상승**: 24h APPROVED, createdAt DESC 상위 10개 (MVP: 투표수 증가량 추후 적용)
  - [x] **카테고리별**: 인증 시 User.interests 기반, 비인증 시 createdAt DESC 상위 10개
- [x] Redis 캐시 적용 (feed:{section}, TTL 5분)
- [x] Response: `{ sections[]{section_type, title, items[]{set_id, type, title, category, thumbnail_url, participants_count, controversy_score}} }`

---

## UC-5. 이상형 월드컵 플레이

> **사용자 스토리**: 사용자가 16강 토너먼트를 시작하고, 매치업별로 선택하며, 브래킷을 확인한다.
> **의존**: UC-3 (ContentSet, Item)

### 5.1 Vote 엔티티
- [x] `vote_id` (UUID PK)
- [x] `user` → User, `content_set` → ContentSet
- [x] `round` (Int, nullable), `match_number` (Int, nullable)
- [x] `winner_item` → Item, `loser_item` → Item
- [x] BaseEntity 상속, `@Table(name = "votes")`
- [x] @Index: (user_id, set_id, round), (set_id, winner_item_id)
- [x] Unique: (user_id, set_id, round, match_number)

### 5.2 VoteRepository
- [x] existsByUserAndContentSetAndRoundAndMatchNumber
- [x] existsByUserAndContentSet
- [x] findByUserAndContentSet, findByContentSet
- [x] countByContentSet, countWinsByItem, countWinsByCountry 등 JPQL 쿼리

### 5.3 API 엔드포인트

#### `GET /api/v1/sets/{id}/play` — 월드컵 플레이 시작
- [x] 인증 필요
- [x] APPROVED + WORLDCUP 타입 확인
- [x] PlayService:
  - [x] 16개 아이템 랜덤 셔플
  - [x] 8매치업 생성 (16강)
  - [x] 브래킷 구조: round 1(8매치) → 2(4) → 3(2) → 4(결승) = 15회
- [x] Response: `{ set_id, type, title, total_rounds, total_matches, items[], initial_matchups[]{match_number, item_a, item_b} }`

#### `GET /api/v1/sets/{id}/bracket` — 브래킷 조회
- [x] 사용자 투표 기록 기반 브래킷 구성
- [x] Response: `{ rounds[]{matches[]{item_a, item_b, winner, round, match_number}} }`

---

## UC-6. 밸런스게임 플레이

> **사용자 스토리**: 사용자가 A vs B 중 하나를 선택하고, 즉시 실시간 투표 비율을 확인한다.
> **의존**: UC-3 (ContentSet, Item), UC-5 (Vote)

### 6.1 API 엔드포인트

#### `GET /api/v1/sets/{id}/play` — 밸런스게임 플레이 시작
- [x] 인증 필요
- [x] APPROVED + BALANCE 타입 확인
- [x] PlayService.getBalancePlay():
  - [x] 2개 아이템(A, B) 반환
  - [x] 이미 투표한 사용자 → 결과 비율도 함께 반환
  - [x] 미투표 사용자 → 아이템만 반환
- [x] Response: `{ set_id, type, title, item_a, item_b, already_voted, result(nullable){...} }`

---

## UC-7. 투표하기

> **사용자 스토리**: 사용자가 선택(투표)을 제출하고, 실시간 결과를 확인한다. 스트릭이 업데이트된다.
> **의존**: UC-5 (Vote), UC-0 (Redis)

### 7.1 API 엔드포인트

#### `POST /api/v1/votes` — 투표 기록
- [x] 인증 필요
- [x] Request: `{ set_id, round(nullable), match_number(nullable), winner_item_id, loser_item_id }`
- [x] VoteService.vote(userId, request):
  - [x] ContentSet 존재 + APPROVED 확인
  - [x] winner/loser item이 해당 set에 속하는지 확인
  - [x] **중복 투표 검사**: 월드컵 (user, set, round, match_number), 밸런스 (user, set)
  - [x] Vote 저장 (MySQL)
  - [x] Redis INCR: `vote:count:{setId}:{winnerItemId}`, `vote:total:{setId}`
  - [x] **스트릭 업데이트**: last_active_date 기반 streak_count 증가/리셋
  - [x] **월드컵 완주**: round=4, match_number=1 투표 시 → INCR `vote:completion:{setId}`
- [x] **밸런스 실시간 결과**: 투표 직후 Redis에서 A/B 카운트 → 비율 계산 반환
- [x] Response: `{ vote_id, real_time_result{set_id, type, items[]{item_id, text, vote_count, percentage}, total_votes, my_choice} }`

---

## UC-8. 결과 조회

> **사용자 스토리**: 사용자가 플레이 후 결과 화면에서 내 선택, 글로벌 순위, 국가별 비교, 논쟁 매치업을 확인한다.
> **의존**: UC-5, UC-7

### 8.1 API 엔드포인트

#### `GET /api/v1/sets/{id}/result` — 결과 조회
- [x] 인증 필요
- [x] ContentSet 조회 (APPROVED만), 타입별 분기

#### 월드컵 결과 (ResultService)
- [x] 내 Top Pick (결승 winner)
- [x] 내 전체 선택 경로 (각 라운드 승자)
- [x] 글로벌 아이템 순위: win_count 기준 정렬 + win_rate
- [x] 가장 논쟁적인 매치업: 50:50에 가장 가까운 매치업
- [x] 국가별 비교: Vote + User country 그룹핑 → 국가별 Top Pick
- [x] 총 참여자 수
- [x] Response: `{ my_top_pick, my_bracket, global_ranking[], most_controversial, country_comparison[], total_participants }`

#### 밸런스게임 결과 (ResultService)
- [x] 내 선택 (winner_item_id)
- [x] 실시간 A/B 비율 (Redis 조회)
- [x] 국가별 비율 차이: Vote + User country → A/B 비율
- [x] 총 참여자 수
- [x] Response: `{ my_choice, item_a{count, percentage}, item_b{count, percentage}, country_comparison[], total_votes }`

---

## UC-9. 공유하기

> **사용자 스토리**: 사용자가 결과를 공유 카드로 만들어 SNS에 공유하고, 공유 링크로 친구가 유입된다.
> **의존**: UC-8

### 9.1 ShareLog 엔티티
- [x] `share_id` (UUID PK), `user` → User (nullable), `content_set` → ContentSet
- [x] `share_code` (String, unique — 8자리 영숫자), `channel` (nullable)
- [x] BaseEntity 상속, `@Table(name = "share_logs")`

### 9.2 ShareLogRepository
- [x] findByShareCode, countByContentSet

### 9.3 API 엔드포인트

#### `GET /api/v1/share/{setId}/card` — 공유 카드 생성
- [x] 인증 불필요 (Optional)
- [x] ShareService:
  - [x] 공유 코드 생성 (8자리 영숫자 + collision retry)
  - [x] ShareLog 저장 + Redis `share:count:{setId}` INCR
  - [x] 딥링크: `/t/{setId}?ref={shareCode}`
  - [x] OG 메타데이터 구성 (title, description, image)
- [x] Response: `{ share_code, deep_link, og_meta{title, description, image_url}, set_summary }`

#### `POST /api/v1/referral/track` — 리퍼럴 유입 추적
- [x] ref 파라미터 → ShareLog 기반 유입 기록

---

## UC-10. 랭킹 조회

> **사용자 스토리**: 사용자가 논쟁/트렌딩/참여/완주율 기준으로 콘텐츠 랭킹을 탐색한다.
> **의존**: UC-4 (SetStats)

### 10.1 API 엔드포인트

#### `GET /api/v1/rankings` — 랭킹 조회
- [x] 인증 Optional
- [x] Query: `period(24h/7d/all)`, `sort`, `category`, `type`, `page`, `size`
- [x] RankingService:
  - [x] MVP: createdAt DESC 정렬 + Redis participants 조회
  - [x] 기간/카테고리/타입 필터 적용
- [x] Redis 캐시 (`ranking:{period}:{sort}:{category}`, TTL 5분)
- [x] Response: `{ period, sort_by, items[]{rank, set_id, title, type, score, participants, controversy_score, thumbnail_url}, page, total_pages }`

---

## UC-11. 내 콘텐츠 관리 (제작자 대시보드)

> **사용자 스토리**: 제작자가 자신이 만든 콘텐츠 목록과 통계를 확인한다.
> **의존**: UC-3, UC-4 (SetStats)

### 11.1 API 엔드포인트

#### `GET /api/v1/sets/my` — 내 콘텐츠 목록
- [x] 인증 필요
- [x] Query: `status(PENDING/APPROVED/REJECTED/all)`, `page`, `size`
- [x] MyContentService:
  - [x] 현재 사용자 ContentSet 목록 조회
  - [x] 콘텐츠별 통계: participants, shareCount (Redis 조회)
  - [x] 하루 생성 제한 잔여: can_create_today, next_reset_at
- [x] Response: `{ create_status{can_create_today, next_reset_at}, sets[]{...}, page, total_elements }`

---

## UC-12. 신고하기

> **사용자 스토리**: 사용자가 부적절한 콘텐츠를 신고한다. 누적 5건 이상이면 자동 비공개 처리된다.
> **의존**: UC-3

### 12.1 Report 엔티티
- [x] `report_id` (UUID PK), `reporter` → User, `content_set` → ContentSet
- [x] `reason` (ReportReason enum), `description` (nullable, max 500자)
- [x] `status` (ReportStatus, default PENDING)
- [x] BaseEntity 상속, `@Table(name = "reports")`
- [x] Unique: (reporter_id, set_id)

### 12.2 ReportRepository
- [x] existsByReporterAndContentSet
- [x] countByContentSetAndStatus
- [x] findByStatus(pageable)

### 12.3 API 엔드포인트

#### `POST /api/v1/reports` — 신고 접수
- [x] 인증 필요
- [x] Request: `{ set_id, reason(ReportReason), description(nullable) }`
- [x] ReportService.report(userId, request):
  - [x] ContentSet 존재 확인
  - [x] 중복 신고 검사 (같은 user + set) → DUPLICATE_RESOURCE
  - [x] Report 저장 (status=PENDING)
  - [x] **자동 비공개**: 해당 set PENDING 신고 5건 이상 → status=REJECTED
- [x] Response: `{ report_id, message }`

---

## UC-13. [운영자] 콘텐츠 모더레이션

> **사용자 스토리**: 운영자가 승인 대기 콘텐츠를 확인하고 승인/반려/삭제한다. 금칙어 목록을 관리한다.
> **의존**: UC-3

### 13.1 API 엔드포인트

#### `GET /api/v1/admin/sets/pending` — 승인 대기열 조회
- [x] ADMIN role 필요, 페이징

#### `PATCH /api/v1/admin/sets/{id}/approve` — 콘텐츠 승인
- [x] status → APPROVED

#### `PATCH /api/v1/admin/sets/{id}/reject` — 콘텐츠 반려
- [x] Request: `{ reason }`, status → REJECTED, reject_reason 저장

#### `DELETE /api/v1/admin/sets/{id}` — 콘텐츠 삭제
- [x] Hard delete

### 13.2 금칙어 관리 API (운영자)
- [x] `GET /api/v1/admin/filters` — 목록 조회
- [x] `POST /api/v1/admin/filters` — 추가
- [x] `DELETE /api/v1/admin/filters/{word}` — 삭제

---

## UC-14. [운영자] 신고 처리 & 계정 관리

> **사용자 스토리**: 운영자가 신고를 확인하고 처리(접수/기각)하며, 악성 사용자를 제재한다.
> **의존**: UC-12

### 14.1 API 엔드포인트

#### `GET /api/v1/admin/reports/pending` — 신고 대기열
- [x] ADMIN role 필요, 페이징

#### `PATCH /api/v1/admin/reports/{id}` — 신고 처리
- [x] Request: `{ action(RESOLVE/DISMISS) }`
- [x] RESOLVE → 신고 처리 (콘텐츠 반려 연동 가능)
- [x] DISMISS → 신고 기각

#### `PATCH /api/v1/admin/users/{id}/ban` — 계정 제재
- [x] User.banned = true

---

## UC-15. 광고 노출 관리

> **사용자 스토리**: 광고가 UX 원칙에 맞게 노출되고, 인터스티셜은 하루 5회까지만 표시된다.
> **의존**: UC-0 (Redis)

### 15.1 API 엔드포인트

#### `POST /api/v1/ads/impression` — 광고 노출 기록
- [x] Request: `{ ad_type(BANNER/INTERSTITIAL/NATIVE), placement, set_id(nullable) }`
- [x] Redis `ad:impression:{userId}:{adType}:{date}` INCR
- [x] 인터스티셜 5회/일 초과 → recorded=false 응답

#### `GET /api/v1/ads/availability` — 광고 가능 여부
- [x] 오늘 인터스티셜 노출 횟수 / 남은 횟수
- [x] canShowInterstitial 플래그

---

## SYS-1. 배치 재집계 (SetStats)

> **시스템 작업**: 5분 주기로 Redis 투표 데이터를 MySQL SetStats 테이블에 재집계한다.

### 배치 스케줄러
- [x] `@EnableScheduling` 활성화 (SchedulingConfig)
- [x] `StatsScheduler` (@Scheduled, fixedRate = 300_000)
- [x] StatsService.recalculate():
  - [x] APPROVED ContentSet 대상 (페이지 단위 처리)
  - [x] Redis → win_count, total_matchups, share_count, completion_count 조회
  - [x] controversy_score = `1 - |win_rate - 0.5| * 2`
  - [x] SetStats upsert

### 수동 재집계 (운영자)
- [x] `POST /api/v1/admin/stats/recalculate` — 전체 재집계
- [x] `POST /api/v1/admin/stats/recalculate/{setId}` — 특정 set 재집계

---

## SYS-2. 시드 데이터 & 문서화 & 모니터링

### 시드 데이터 (Cold Start 대응)
- [x] 시드 콘텐츠 50~100개 SQL 준비 (`data-seed.sql`, 52개 세트)
- [x] 월드컵 12개, 밸런스 40개, 8개 카테고리 고르게 분배
- [x] status = APPROVED

### API 문서화
- [x] Swagger/OpenAPI (springdoc-openapi v3.0.1) 설정 (`OpenApiConfig.kt`)
- [x] 각 엔드포인트 설명 + Request/Response 예시 (15개 컨트롤러 @Tag/@Operation/@ApiResponse + 22개 DTO @Schema)

### 로깅 & 모니터링
- [x] API 요청/응답 로깅 (CommonsRequestLoggingFilter)
- [x] 투표/UGC생성/공유 이벤트 로깅 (`EventLoggingService` — GA4 연동 대비)
- [x] 에러 로깅 (GlobalExceptionHandler에서 스택트레이스 + 요청 정보)

---

## SYS-3. 다국어(i18n) 지원

> **시스템 작업**: 사용자 대면 런타임 텍스트를 Spring MessageSource 기반 다국어로 전환한다.
> 지원 언어: 한국어(ko, 기본), 영어(en), 일본어(ja), 프랑스어(fr), 스페인어(es)

### 메시지 번들
- [x] `messages.properties` (fallback, 한국어) 생성
- [x] `messages_ko.properties` 생성
- [x] `messages_en.properties` 생성
- [x] `messages_ja.properties` 생성
- [x] `messages_fr.properties` 생성
- [x] `messages_es.properties` 생성
- [x] 메시지 키: 에러(error.*), 피드 제목(feed.*), 콘텐츠 타입(content_type.*), OG 설명(og.description.*), 연령대(age_group.*)

### i18n 인프라
- [x] `MessageConfig` — `ReloadableResourceBundleMessageSource` + `AcceptHeaderLocaleResolver` 빈 등록
- [x] `UserLocaleInterceptor` — 인증 유저의 `User.language` → `LocaleContextHolder` 반영
- [x] `WebMvcConfig` — `UserLocaleInterceptor` 등록 (`/api/**`)
- [x] `MessageService` — `MessageSource` 래퍼 (`get(code, args)`, `getErrorMessage(errorCode)`)

### 기존 코드 i18n 적용
- [x] `GlobalExceptionHandler` — `messageService.getErrorMessage()` 사용
- [x] `FeedService` — 섹션 제목 `messageService.get("feed.{type}")` 사용
- [x] `ShareService` — OG description `messageService.get("og.description.{type}", category)` 사용
- [x] `OgImageService` — 타입 배지 `messageService.get("content_type.{type}")` 사용
- [x] `ResultService` — 연령대 라벨 `messageService.get("age_group.*")` 사용

### 검증
- [x] `compileKotlin` 성공 (경고 없음)
- [x] `compileTestKotlin` 성공

---

## TEST. 테스트

### Service 단위 테스트 (MockK, 62개 테스트 케이스)
- [x] `AuthServiceTest` (6): 신규/기존 Google 로그인, 잘못된 idToken, Refresh Token Rotation, 로그아웃
- [x] `UserServiceTest` (7): 프로필 조회(daily_create_remaining), 부분 업데이트, 온보딩 완료 판정
- [x] `ContentServiceTest` (11): 월드컵(16개)/밸런스(2개) 생성, 아이템 수 불일치, 하루 1회 초과, UTC 리셋 후 재생성, 금칙어 거부
- [x] `VoteServiceTest` (10): 월드컵/밸런스 투표 성공, 중복 투표, 존재하지 않는 set, 잘못된 item
- [x] `StatsServiceTest` (6): controversy_score 계산 (50:50→1.0, 100:0→0.0, 70:30→0.6), 배치 재집계
- [x] `FeedServiceTest` (8): 섹션별 정렬 로직 (오늘의 월드컵, 핫한 논쟁, 급상승, 카테고리별), Redis 캐시
- [x] `ReportServiceTest` (6): 신고 성공, 중복 신고 거부, 5건 누적 시 자동 비공개
- [x] `ContentFilterServiceTest` (7): 금칙어 탐지, 정상 텍스트 통과, 대소문자 무관

### Controller 통합 테스트 (@WebMvcTest, 28개 테스트 케이스)
- [x] `AuthControllerTest` (6): POST /auth/google (200, 400), POST /auth/refresh (200, 401), DELETE /auth/logout (204, 400)
- [x] `UserControllerTest` (4): GET /users/me (200, 401), PATCH /users/me (200, 400)
- [x] `ContentControllerTest` (7): POST /sets (201, 429, 400, 401), GET /sets/{id} (200, 404), DELETE /sets/{id} (204, 401)
- [x] `VoteControllerTest` (3): POST /votes (201, 409, 401)
- [x] `FeedControllerTest` (2): GET /feed (200 인증O/X)
- [x] `RankingControllerTest` (2): GET /rankings (200, 필터 조합)
- [x] `ReportControllerTest` (3): POST /reports (201, 409, 401)
- [x] `AdminContentControllerTest` (2): PATCH /admin/sets/{id}/approve (200 ADMIN)

---

## 진행 상태 요약

| 유즈케이스 | 설명 | 상태 |
|-----------|------|------|
| UC-0 | 프로젝트 기반 설정 | ✅ 완료 |
| UC-1 | Google 소셜 로그인 & 회원가입 | ✅ 완료 |
| UC-2 | 온보딩 & 프로필 관리 | ✅ 완료 |
| UC-3 | UGC 콘텐츠 생성 | ✅ 완료 |
| UC-4 | 홈 피드 탐색 | ✅ 완료 |
| UC-5 | 이상형 월드컵 플레이 | ✅ 완료 |
| UC-6 | 밸런스게임 플레이 | ✅ 완료 |
| UC-7 | 투표하기 | ✅ 완료 |
| UC-8 | 결과 조회 | ✅ 완료 |
| UC-9 | 공유하기 | ✅ 완료 |
| UC-10 | 랭킹 조회 | ✅ 완료 |
| UC-11 | 내 콘텐츠 관리 | ✅ 완료 |
| UC-12 | 신고하기 | ✅ 완료 |
| UC-13 | [운영자] 콘텐츠 모더레이션 | ✅ 완료 |
| UC-14 | [운영자] 신고 처리 & 계정 관리 | ✅ 완료 |
| UC-15 | 광고 노출 관리 | ✅ 완료 |
| SYS-1 | 배치 재집계 | ✅ 완료 |
| SYS-2 | 시드 데이터 & 문서화 | ✅ 완료 (엔드포인트별 @Operation 어노테이션은 점진적 추가) |
| SYS-3 | 다국어(i18n) 지원 | ✅ 완료 (ko/en/ja/fr/es, MessageSource + LocaleContextHolder) |
| TEST | 테스트 | ✅ 완료 (Service 62개 + Controller 28개 = 90개 테스트) |
