# PICKLY — Technical Design Document

> **Version**: 1.0 | **Last Updated**: 2026-02-22
> **Author**: 채주혁 | **Status**: Phase 1 MVP 개발 중

---

## 1. 프로젝트 개요

PICKLY는 **이상형 월드컵 · 밸런스 게임 · 랭킹 투표**를 하나의 플랫폼에서 제공하는 참여형 소셜 데이터 플랫폼이다.
사용자가 A vs B 선택을 플레이하고, 축적된 투표 데이터로 논쟁/트렌드/국가별 차이를 시각화한다.

- **1인 기획/디자인/개발** 프로젝트
- **Phase 1 MVP** 8주 목표 (현재 진행 중)

---

## 2. 목표 / 비목표

### 2.1 Phase 1 목표

| 분류 | 목표 | 비고 |
|------|------|------|
| 인증 | Google 소셜 로그인 + JWT 기반 인증 | Refresh Token Rotation |
| 콘텐츠 | UGC 생성 (월드컵/밸런스/랭킹) | 하루 1회 제한, 승인제 |
| 플레이 | 이상형 월드컵 16강 토너먼트 + 밸런스 A vs B | 실시간 투표 비율 |
| 피드 | 홈 피드 (오늘의 월드컵 / 핫한 논쟁 / 급상승 / 카테고리별) | Redis 캐시 |
| 결과 | 글로벌/국가별 비교 + 논쟁 지표 + 공유 카드 | OG 이미지 |
| 관리 | 운영자 모더레이션 (승인/반려/삭제/계정 제재) | 금칙어 자동 필터 |
| 신고 | 사용자 신고 접수 + 5건 누적 시 자동 비공개 | |
| 광고 | 배너/인터스티셜/네이티브 광고 슬롯 | UX 원칙 준수 |

### 2.2 Phase 1 비목표 (하지 않는 것)

- 실시간 라이브 룸 / 스트리밍 연동
- 커뮤니티 번역(크라우드 번역), 수익 배분
- 네이티브 앱 출시 (PWA 우선)
- 결제/구독 시스템
- 댓글/커뮤니티 기능

### 2.3 Phase 2+ 로드맵

| Phase | 주요 기능 |
|-------|-----------|
| Phase 2 (성장) | 랭킹투표 모드, Apple/Google 로그인, 스폰서드 콘텐츠, 다국어 확대, 제작자 신뢰도 시스템 |
| Phase 3 (확장) | B2B 데이터 리서치, 프리미엄 구독, 커뮤니티(댓글/리액션), PWA/네이티브 앱 |

---

## 3. 기술 스택

### 3.1 전체 스택

| 계층 | 기술 | 버전 | 선정 이유 |
|------|------|------|-----------|
| **Backend** | Spring Boot + Kotlin | 4.0.3 / Kotlin 2.2 | 개발자 주 기술스택, 타입 안전성 |
| **Runtime** | JDK | 21 (LTS) | 최신 LTS, Virtual Thread 지원 |
| **Build** | Gradle (Kotlin DSL) | 9.3.1 | Kotlin 프로젝트에 최적 |
| **Database** | MySQL | 8.x | 주 데이터 저장소 |
| **Cache** | Redis | 7.x | 실시간 투표 집계, 캐시, Refresh Token |
| **Frontend** | Next.js (App Router) + TypeScript | 15.x | SSR/SSG, OG 태그 처리 |
| **Infra** | Vercel (FE) + AWS or Railway (BE) | - | 1인 운영 최적화 |
| **Image/CDN** | Cloudflare Images / S3 + CloudFront | - | UGC 이미지 + 공유 카드 |

### 3.2 Backend 주요 의존성

```
spring-boot-starter-data-jpa        # JPA/Hibernate ORM
spring-boot-starter-data-redis       # Redis 연동
spring-boot-starter-security         # 인증/인가
spring-boot-starter-validation       # Bean Validation
spring-boot-starter-webmvc           # REST API

jackson-module-kotlin                # Kotlin JSON 직렬화
io.jsonwebtoken:jjwt-api/impl/jackson  # JWT 발급/검증 (v0.12.6)
google-api-client                    # Google ID Token 검증 (v2.7.2)
mysql-connector-j                    # MySQL 드라이버

# Test
h2                                   # In-memory DB (테스트)
mockk                                # Kotlin 모킹 (v1.13.16)
springmockk                          # Spring + MockK 통합 (v4.0.2)
```

### 3.3 Kotlin/JPA 플러그인 설정

```kotlin
// allOpen: JPA 엔티티의 프록시 생성을 위해 open 클래스로 변환
allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.MappedSuperclass")
    annotation("jakarta.persistence.Embeddable")
}

// 컴파일러: JSR-305 strict null-safety
compilerOptions {
    freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
}
```

---

## 4. 시스템 아키텍처

### 4.1 전체 아키텍처

```
┌─────────────────────────────────────────────────────────────────┐
│                        Client (Browser)                         │
│                   Next.js (App Router) + PWA                    │
└───────────────────────────┬─────────────────────────────────────┘
                            │ HTTPS (REST API)
                            ▼
┌─────────────────────────────────────────────────────────────────┐
│                     API Gateway / CORS                          │
│                  (Spring Security Filter)                       │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐       │
│  │   Auth   │  │   User   │  │ Content  │  │  Report  │       │
│  │ (Google  │  │ (Profile │  │ (UGC,    │  │ (신고,   │       │
│  │  OAuth,  │  │  온보딩) │  │  투표,   │  │  모더    │       │
│  │  JWT)    │  │          │  │  피드)   │  │  레이션) │       │
│  └────┬─────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘       │
│       │             │             │              │              │
│  ┌────┴─────────────┴─────────────┴──────────────┴─────┐       │
│  │                   Service Layer                      │       │
│  │         (비즈니스 로직, 트랜잭션 관리)               │       │
│  └────┬─────────────┬─────────────┬──────────────┬─────┘       │
│       │             │             │              │              │
│  Spring Boot 4.0 + Kotlin (JDK 21)                             │
│                                                                 │
└───────┬─────────────┬─────────────┬──────────────┬─────────────┘
        │             │             │              │
        ▼             ▼             ▼              ▼
┌──────────────┐ ┌──────────┐ ┌─────────┐ ┌──────────────┐
│    MySQL     │ │  Redis   │ │  S3 /   │ │   Google     │
│  (주 데이터) │ │ (캐시,   │ │  CDN    │ │   OAuth      │
│              │ │  투표,   │ │ (이미지)│ │   (ID Token  │
│ User         │ │  토큰)   │ │         │ │    검증)     │
│ ContentSet   │ │          │ │         │ │              │
│ Item         │ │          │ │         │ │              │
│ Vote         │ │          │ │         │ │              │
│ SetStats     │ │          │ │         │ │              │
│ Report       │ │          │ │         │ │              │
│ ShareLog     │ │          │ │         │ │              │
└──────────────┘ └──────────┘ └─────────┘ └──────────────┘
```

### 4.2 Package-by-Feature 구조

```
pickly/src/main/kotlin/com/example/pickly/
├── PicklyApplication.kt
│
├── common/                          # 공통 모듈
│   ├── domain/
│   │   ├── BaseEntity.kt           # @MappedSuperclass (createdAt, updatedAt)
│   │   └── SpiceLevel.kt           # enum: MILD, MEDIUM, HOT
│   ├── exception/
│   │   ├── ErrorCode.kt            # HTTP 상태 + 에러 코드 중앙 관리
│   │   ├── BusinessException.kt    # ErrorCode 기반 런타임 예외
│   │   └── GlobalExceptionHandler.kt  # @RestControllerAdvice
│   └── response/
│       ├── ApiResponse.kt          # 통일 응답 래퍼: { success, data, code, message, timestamp }
│       └── PageResponse.kt         # 페이징 응답 래퍼
│
├── config/                          # 설정
│   ├── CorsConfig.kt               # CORS 허용 도메인
│   ├── JpaConfig.kt                # @EnableJpaAuditing
│   ├── RedisConfig.kt              # LettuceConnectionFactory, RedisTemplate
│   └── WebMvcConfig.kt             # ArgumentResolver 등록
│
├── infrastructure/                  # 인프라 서비스
│   └── redis/
│       └── RedisService.kt         # Redis 유틸 (increment, get, set+TTL)
│
├── auth/                            # 인증 도메인
│   ├── controller/AuthController.kt
│   ├── service/AuthService.kt
│   ├── dto/                         # GoogleLoginRequest, RefreshRequest, AuthResponse 등
│   ├── security/                    # SecurityConfig, JwtAuthFilter, @CurrentUser
│   └── infrastructure/              # JwtTokenProvider, GoogleTokenVerifier, RefreshTokenService
│
├── user/                            # 사용자 도메인
│   ├── controller/UserController.kt
│   ├── service/UserService.kt
│   ├── dto/                         # UserProfileResponse, UpdateProfileRequest
│   ├── domain/                      # User, UserRole
│   └── repository/UserRepository.kt
│
├── content/                         # 콘텐츠 도메인
│   ├── controller/ContentController.kt
│   ├── service/ContentService.kt
│   ├── dto/                         # CreateContentSetRequest, ContentSetResponse
│   ├── domain/                      # ContentSet, Item, ContentType, ContentStatus
│   └── repository/                  # ContentSetRepository, ItemRepository
│
└── report/                          # 신고 도메인
    └── domain/                      # ReportReason, ReportStatus
```

### 4.3 계층 구조 (Layered Architecture)

```
┌─────────────────────────────────────────────────┐
│  Controller Layer                               │
│  @RestController + @RequestMapping              │
│  요청 검증(@Valid), 응답 래핑(ApiResponse)      │
├─────────────────────────────────────────────────┤
│  Service Layer                                  │
│  @Service + @Transactional                      │
│  비즈니스 로직, 도메인 규칙 적용                │
├─────────────────────────────────────────────────┤
│  Repository Layer                               │
│  JpaRepository<Entity, ID>                      │
│  데이터 접근, 쿼리 메서드                       │
├─────────────────────────────────────────────────┤
│  Domain Layer                                   │
│  @Entity (BaseEntity 상속)                      │
│  엔티티, Enum, 값 객체                          │
└─────────────────────────────────────────────────┘
```

---

## 5. ERD (Entity Relationship Diagram)

### 5.1 Mermaid ERD

```mermaid
erDiagram
    users ||--o{ content_set : creates
    users ||--o{ vote : votes
    users ||--o{ report : reports
    users ||--o{ share_log : shares

    content_set ||--|{ item : contains
    content_set ||--o{ vote : receives
    content_set ||--o{ set_stats : has
    content_set ||--o{ report : reported
    content_set ||--o{ share_log : shared

    item ||--o{ vote : winner_or_loser
    item ||--o{ set_stats : tracked

    users {
        UUID user_id PK
        string provider
        string provider_id
        string email UK
        string nickname
        string profile_image_url
        string language
        string country
        json interests
        enum spice_level "MILD | MEDIUM | HOT"
        boolean onboarding_completed
        int daily_create_count
        date last_create_date
        int streak_count
        date last_active_date
        enum role "USER | ADMIN"
        boolean banned
        datetime created_at
        datetime updated_at
    }

    content_set {
        UUID set_id PK
        enum type "WORLDCUP | BALANCE | RANKING"
        string title
        string category
        enum spice_level "MILD | MEDIUM | HOT"
        string language
        enum status "PENDING | APPROVED | REJECTED"
        UUID created_by FK
        datetime created_at
        datetime updated_at
    }

    item {
        UUID item_id PK
        UUID set_id FK
        string text
        string image_url "nullable"
        int position
        datetime created_at
        datetime updated_at
    }

    vote {
        bigint vote_id PK
        UUID user_id FK
        UUID set_id FK
        int round "nullable (BALANCE=null)"
        int match_number "nullable"
        UUID winner_item_id FK
        UUID loser_item_id FK
        datetime created_at
    }

    set_stats {
        bigint id PK
        UUID set_id FK
        UUID item_id FK
        int win_count
        int total_matchups
        float controversy_score
        int share_count
        int completion_count
        datetime updated_at
    }

    report {
        bigint report_id PK
        UUID reporter_id FK
        UUID set_id FK
        enum reason "HATE | HARASSMENT | SEXUAL | ..."
        string description "nullable"
        enum status "PENDING | RESOLVED | DISMISSED"
        datetime created_at
    }

    share_log {
        bigint share_id PK
        UUID user_id FK "nullable"
        UUID set_id FK
        string share_code UK
        string channel "nullable"
        datetime created_at
    }
```

### 5.2 테이블 관계 요약

| 관계 | 설명 | 카디널리티 |
|------|------|-----------|
| `users` → `content_set` | 사용자가 콘텐츠 생성 | 1:N |
| `content_set` → `item` | 콘텐츠가 아이템 포함 | 1:N (WORLDCUP=16, BALANCE=2, RANKING=5~10) |
| `users` → `vote` | 사용자가 투표 | 1:N |
| `content_set` → `vote` | 콘텐츠에 투표 기록 | 1:N |
| `item` → `vote` | 아이템이 승자/패자로 참조 | 1:N (winner/loser) |
| `content_set` + `item` → `set_stats` | 콘텐츠별 아이템 통계 | 1:N (Unique: set_id + item_id) |
| `users` → `report` | 사용자가 신고 | 1:N (Unique: reporter + set) |
| `users` → `share_log` | 사용자가 공유 | 1:N |

### 5.3 인덱스 전략

| 테이블 | 인덱스 | 용도 |
|--------|--------|------|
| `users` | `(provider, provider_id)` UNIQUE | 소셜 로그인 조회 |
| `users` | `(email)` UNIQUE | 이메일 중복 검사 |
| `content_set` | `(status, created_at)` | 피드 조회 (APPROVED + 최신순) |
| `content_set` | `(type, status)` | 타입별 피드 필터 |
| `content_set` | `(created_by)` | 내 콘텐츠 목록 |
| `vote` | `(user_id, set_id, round, match_number)` UNIQUE | 중복 투표 방지 |
| `vote` | `(set_id, winner_item_id)` | 아이템별 승리 집계 |
| `set_stats` | `(set_id, item_id)` UNIQUE | 통계 upsert |
| `report` | `(reporter_id, set_id)` UNIQUE | 중복 신고 방지 |

---

## 6. 인증/인가 아키텍처

### 6.1 인증 플로우

```
┌──────────┐       ┌──────────┐       ┌──────────┐       ┌──────────┐
│  Client  │       │  Server  │       │  Google  │       │  Redis   │
└────┬─────┘       └────┬─────┘       └────┬─────┘       └────┬─────┘
     │ 1. Google Sign-In│                  │                   │
     │ ─────────────────┼──────────────────>                   │
     │                  │ idToken          │                   │
     │ 2. POST /auth/google { idToken }    │                   │
     │ ─────────────────>                  │                   │
     │                  │ 3. 토큰 검증      │                   │
     │                  │ ─────────────────>                   │
     │                  │ <── sub,email ───│                   │
     │                  │                  │                   │
     │                  │ 4. User 조회/생성 │                   │
     │                  │ (MySQL)          │                   │
     │                  │                  │                   │
     │                  │ 5. JWT Access Token 생성 (1h)        │
     │                  │ 6. Refresh Token 저장                │
     │                  │ ─────────────────────────────────────>
     │                  │                  │    SET refresh:    │
     │                  │                  │    token:{rt}=uid  │
     │                  │                  │    TTL 30d         │
     │ <── { access_token, refresh_token } │                   │
     │                  │                  │                   │
```

### 6.2 토큰 전략

| 토큰 | 타입 | 저장소 | TTL | 용도 |
|------|------|--------|-----|------|
| Access Token | JWT (HS256) | 클라이언트 메모리 | 1시간 | API 인증 (Authorization: Bearer) |
| Refresh Token | Opaque (UUID v4) | Redis | 30일 | Access Token 재발급 |

- **Refresh Token Rotation**: 재발급 시 기존 토큰 삭제 + 신규 발급 (탈취 감지)
- **로그아웃**: Redis에서 Refresh Token 즉시 삭제

### 6.3 Security Filter Chain

```
Request
  │
  ▼
JwtAuthenticationFilter (OncePerRequestFilter)
  │ Authorization: Bearer {token} 추출
  │ ├─ 유효 → SecurityContext에 Authentication 설정
  │ ├─ 없음 → 인증 없이 통과 (Optional 인증 대응)
  │ └─ 만료 → 401 응답
  ▼
SecurityConfig (authorizeHttpRequests)
  │ permitAll:  POST /auth/google, /auth/refresh, GET /feed, /rankings, /share/**
  │ ADMIN:      /admin/**
  │ authenticated: /api/v1/** (나머지)
  ▼
Controller → @CurrentUser userId: UUID
```

---

## 7. API 설계

### 7.1 엔드포인트 전체 목록

| Method | Endpoint | 설명 | 인증 | 상태 |
|--------|----------|------|------|------|
| `POST` | `/api/v1/auth/google` | Google 로그인 | - | Done |
| `POST` | `/api/v1/auth/refresh` | Access Token 재발급 | - | Done |
| `DELETE` | `/api/v1/auth/logout` | 로그아웃 | Required | Done |
| `GET` | `/api/v1/users/me` | 내 프로필 조회 | Required | Done |
| `PATCH` | `/api/v1/users/me` | 내 프로필 수정 | Required | Partial |
| `POST` | `/api/v1/sets` | UGC 콘텐츠 생성 | Required | Done |
| `GET` | `/api/v1/sets/{id}` | 콘텐츠 상세 조회 | Required | TODO |
| `DELETE` | `/api/v1/sets/{id}` | 콘텐츠 삭제 | Required | TODO |
| `GET` | `/api/v1/sets/my` | 내 콘텐츠 목록/통계 | Required | TODO |
| `GET` | `/api/v1/feed` | 홈 피드 조회 | Optional | TODO |
| `GET` | `/api/v1/sets/{id}/play` | 플레이 세션 시작 | Required | TODO |
| `POST` | `/api/v1/votes` | 투표 기록 | Required | TODO |
| `GET` | `/api/v1/sets/{id}/result` | 결과 조회 | Required | TODO |
| `GET` | `/api/v1/rankings` | 랭킹 조회 | Optional | TODO |
| `POST` | `/api/v1/reports` | 신고 접수 | Required | TODO |
| `GET` | `/api/v1/share/{set_id}/card` | 공유 카드 OG 이미지 | - | TODO |
| `PATCH` | `/api/v1/admin/sets/{id}/approve` | 콘텐츠 승인 | ADMIN | TODO |
| `PATCH` | `/api/v1/admin/sets/{id}/reject` | 콘텐츠 반려 | ADMIN | TODO |

### 7.2 응답 형식

모든 API는 통일된 `ApiResponse<T>` 래퍼를 사용한다.

**성공 응답**
```json
{
  "success": true,
  "data": { ... },
  "timestamp": "2026-02-22T12:00:00Z"
}
```

**에러 응답**
```json
{
  "success": false,
  "code": "CONTENT_004",
  "message": "일일 생성 한도를 초과했습니다",
  "timestamp": "2026-02-22T12:00:00Z"
}
```

### 7.3 에러 코드 체계

| HTTP | 코드 | 설명 |
|------|------|------|
| 400 | `COMMON_001` | 잘못된 입력값 |
| 400 | `CONTENT_001` | 아이템 수가 올바르지 않음 |
| 400 | `CONTENT_002` | 콘텐츠 정책 위반 (금칙어) |
| 400 | `AUTH_001` | 유효하지 않은 토큰 |
| 401 | `AUTH_002` | 인증 필요 |
| 401 | `AUTH_003` | 토큰 만료 |
| 403 | `AUTH_004` | 접근 권한 없음 |
| 403 | `AUTH_005` | 정지된 계정 |
| 404 | `USER_001` | 사용자 없음 |
| 404 | `CONTENT_003` | 콘텐츠 없음 |
| 409 | `COMMON_003` | 중복 리소스 |
| 409 | `VOTE_001` | 이미 투표함 |
| 429 | `CONTENT_004` | 일일 생성 한도 초과 |
| 500 | `COMMON_999` | 서버 내부 오류 |

---

## 8. 핵심 비즈니스 로직

### 8.1 UGC 콘텐츠 생성

```
사용자 요청 (POST /api/v1/sets)
  │
  ▼
① User 조회 (userId → MySQL)
  │ 실패 → 404 USER_NOT_FOUND
  ▼
② 일일 제한 체크 (UTC 0시 기준)
  │ lastCreateDate == today && dailyCreateCount >= 1
  │ → 429 DAILY_LIMIT_EXCEEDED
  ▼
③ 타입별 아이템 수 검증
  │ WORLDCUP: 정확히 16개
  │ BALANCE:  정확히 2개
  │ RANKING:  5~10개
  │ 불일치 → 400 INVALID_ITEM_COUNT
  ▼
④ ContentSet 엔티티 생성 (status=PENDING)
  │ + Item 엔티티들 생성 (position=index)
  ▼
⑤ contentSetRepository.save()
  │ Cascade ALL → Item도 함께 저장
  ▼
⑥ User.dailyCreateCount / lastCreateDate 업데이트
  │
  ▼
⑦ 201 Created + ContentSetResponse 반환
```

### 8.2 실시간 투표 집계

```
투표 요청 (POST /api/v1/votes)
  │
  ▼
① ContentSet 확인 (APPROVED 상태만)
② 아이템 소속 검증 (winner/loser가 해당 set에 속하는지)
③ 중복 투표 검사
  │ 월드컵: (user, set, round, match_number)
  │ 밸런스: (user, set)
  ▼
④ Vote 저장 (MySQL)
⑤ Redis INCR 즉시 반영
  │ vote:count:{setId}:{winnerItemId}
  │ vote:total:{setId}
  ▼
⑥ 스트릭 업데이트 (last_active_date → streak_count)
⑦ 밸런스: Redis에서 A/B 카운트 → 실시간 비율 반환
```

### 8.3 피드 노출 로직

| 섹션 | 정렬 기준 | 캐시 |
|------|-----------|------|
| 오늘의 월드컵 | 24h APPROVED WORLDCUP, (참여수×0.6 + 완주율×0.4) 상위 10개 | `feed:worldcup` TTL 5분 |
| 핫한 논쟁 | `controversy_score` 높은 순, 밸런스 우선 | `feed:controversy` TTL 5분 |
| 급상승 | 24h 투표수 증가량 상위 10개 | `feed:trending` TTL 5분 |
| 카테고리별 | 인증 시 User.interests 기반 / 비인증 시 참여수 상위 | `feed:category:{cat}` TTL 5분 |

### 8.4 논쟁도 점수 (Controversy Score)

```
controversy_score = 1 - |win_rate - 0.5| × 2

Examples:
  50:50 → 1 - |0.5 - 0.5| × 2 = 1.0  (최대 논쟁)
  70:30 → 1 - |0.7 - 0.5| × 2 = 0.6
 100:0  → 1 - |1.0 - 0.5| × 2 = 0.0  (논쟁 없음)
```

---

## 9. Redis 키 전략

| 키 패턴 | 값 | TTL | 용도 |
|---------|-----|-----|------|
| `refresh:token:{refreshToken}` | userId (UUID) | 30일 | Refresh Token → userId 역조회 |
| `vote:count:{setId}:{itemId}` | 정수 (INCR) | - | 아이템별 투표 수 (실시간) |
| `vote:total:{setId}` | 정수 (INCR) | - | 콘텐츠 총 투표 수 |
| `vote:completion:{setId}` | 정수 (INCR) | - | 월드컵 완주 수 |
| `share:count:{setId}` | 정수 (INCR) | - | 공유 횟수 |
| `ranking:{period}:{sortBy}:{category}` | JSON | 5분 | 랭킹 캐시 |
| `feed:{section}` | JSON | 5분 | 피드 섹션 캐시 |
| `ad:impression:{userId}:{date}` | 정수 (INCR) | 1일 | 일일 광고 노출 카운트 |

---

## 10. 배치 처리

### 10.1 SetStats 재집계 스케줄러

```
@EnableScheduling
@Scheduled(fixedRate = 300_000)  // 5분 주기

StatsService.recalculate():
  1. APPROVED ContentSet 목록 조회
  2. Redis → win_count, total_matchups, share_count, completion_count 조회
  3. controversy_score 계산
  4. MySQL SetStats 테이블에 upsert (bulk update)
```

**목적**: Redis의 실시간 데이터를 MySQL에 주기적으로 동기화하여 데이터 정합성 확보 + 복잡한 쿼리 지원

---

## 11. 게임 모드별 기술 명세

### 11.1 이상형 월드컵

| 항목 | 값 |
|------|-----|
| 아이템 수 | 16개 (고정) |
| 라운드 구조 | 16강(8매치) → 8강(4) → 4강(2) → 결승(1) = 총 15회 선택 |
| 셔플 | 플레이 시작 시 16개 아이템 랜덤 셔플 |
| 브래킷 | 클라이언트에서 시각화, 서버는 라운드별 투표 기록 |
| 완주 판정 | round=4, match_number=1 투표 시 Redis `vote:completion` INCR |

### 11.2 밸런스 게임

| 항목 | 값 |
|------|-----|
| 아이템 수 | 2개 (A vs B) |
| 소요 시간 | ~5초 |
| 실시간 결과 | 투표 즉시 Redis에서 A/B 카운트 조회 → 비율 계산 반환 |
| 중복 투표 | (user_id, set_id) 기준 1회만 |

### 11.3 랭킹 투표 (Phase 2)

| 항목 | 값 |
|------|-----|
| 아이템 수 | 5~10개 |
| 형식 | 드래그&드롭으로 Top 3~5 순위 매기기 |
| 결과 | 전체 유저 평균 랭킹 vs 내 랭킹 비교 |

---

## 12. 코딩 컨벤션

### 12.1 네이밍 규칙

| 대상 | 규칙 | 예시 |
|------|------|------|
| 패키지 | Package-by-Feature | `com.example.pickly.content` |
| 엔티티 클래스 | PascalCase | `ContentSet`, `SetStats` |
| 테이블명 | snake_case | `content_set`, `set_stats` |
| API 경로 | kebab-case, 복수형 | `/api/v1/sets`, `/api/v1/votes` |
| 변수/함수 | camelCase | `dailyCreateCount`, `createContentSet()` |
| 상수/Enum | UPPER_SNAKE_CASE | `WORLDCUP`, `BALANCE`, `PENDING` |
| DTO | data class, Request/Response 분리 | `CreateContentSetRequest`, `ContentSetResponse` |

### 12.2 프로젝트 규칙

- 엔티티: `domain/` 패키지, `BaseEntity` 상속 (createdAt, updatedAt 자동 관리)
- PK 전략: UUID (`BINARY(16)`) + `GenerationType.UUID`
- 예외: `BusinessException(ErrorCode.XXX)`으로 throw → `GlobalExceptionHandler`에서 전역 처리
- 트랜잭션: Service 레이어에서 `@Transactional` 관리
- DTO 변환: Response DTO에 `companion object { fun from(entity) }` 패턴 사용
- 인증: `@CurrentUser userId: UUID` 커스텀 어노테이션으로 현재 사용자 주입

---

## 13. 구현 진행 상태

| 유즈케이스 | 설명 | 상태 |
|-----------|------|------|
| UC-0 | 프로젝트 기반 설정 (패키지, 의존성, 설정, 공통 응답/예외, Redis) | Done |
| UC-1 | Google 소셜 로그인 & 회원가입 (JWT, Refresh Token, Security) | Done |
| UC-2 | 온보딩 & 프로필 관리 | Partial |
| UC-3 | UGC 콘텐츠 생성 (POST /api/v1/sets) | In Progress |
| UC-4 | 홈 피드 탐색 | TODO |
| UC-5 | 이상형 월드컵 플레이 | TODO |
| UC-6 | 밸런스게임 플레이 | TODO |
| UC-7 | 투표하기 | TODO |
| UC-8 | 결과 조회 | TODO |
| UC-9 | 공유하기 | TODO |
| UC-10 | 랭킹 조회 | TODO |
| UC-11 | 내 콘텐츠 관리 (제작자 대시보드) | TODO |
| UC-12 | 신고하기 | TODO |
| UC-13 | [운영자] 콘텐츠 모더레이션 | TODO |
| UC-14 | [운영자] 신고 처리 & 계정 관리 | TODO |
| UC-15 | 광고 노출 관리 | TODO |
| SYS-1 | 배치 재집계 (SetStats) | TODO |
| SYS-2 | 시드 데이터 & 문서화 & 모니터링 | TODO |
| TEST | 테스트 (Service 단위 + Controller 통합) | TODO |

### 구현된 파일 목록 (46개)

```
common/  (6 files)  ── BaseEntity, SpiceLevel, ErrorCode, BusinessException, GlobalExceptionHandler, ApiResponse, PageResponse
config/  (4 files)  ── CorsConfig, JpaConfig, RedisConfig, WebMvcConfig
infrastructure/ (1) ── RedisService
auth/    (11 files) ── AuthController, AuthService, SecurityConfig, JwtAuthFilter, CurrentUser, CurrentUserResolver,
                       UserPrincipal, JwtTokenProvider, GoogleTokenVerifier, RefreshTokenService, DTOs
user/    (6 files)  ── UserController, UserService, User, UserRole, UserRepository, DTOs
content/ (8 files)  ── ContentController, ContentService, ContentSet, Item, ContentType, ContentStatus,
                       ContentSetRepository, ItemRepository, DTOs
report/  (2 files)  ── ReportReason, ReportStatus
```

---

## 14. 리스크 & 기술적 고려사항

| 리스크 | 영향 | 대응 |
|--------|------|------|
| 투표 데이터 정합성 (Redis ↔ MySQL) | 높음 | 5분 배치 재집계 + Redis 원본 데이터 보존 |
| UGC 품질 저하 | 높음 | 하루 1회 제한 + 금칙어 자동 필터 + 운영자 승인제 |
| Cold Start (콘텐츠 부족) | 높음 | 시드 콘텐츠 50~100개 선제작 (status=APPROVED) |
| 봇/어뷰징 | 중간 | 하루 1회 생성 제한 + 중복 투표 방지 (DB Unique) |
| 1인 운영 병목 | 중간 | 자동화 최대화 (자동 필터, 5건 자동 비공개, 배치 집계) |
| Redis 장애 시 투표 유실 | 중간 | MySQL에 Vote 원본 저장, Redis는 실시간 카운트 캐시 역할 |

---

*PICKLY Tech Design v1.0 — End of Document*
