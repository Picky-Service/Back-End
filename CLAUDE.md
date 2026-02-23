# PICKLY — Project Guide

## 프로젝트 개요

PICKLY는 **이상형 월드컵 · 밸런스 게임 · 랭킹 투표**를 제공하는 참여형 소셜 데이터 플랫폼이다.
사용자가 A vs B 선택을 플레이하고, 축적된 투표 데이터로 논쟁/트렌드/국가별 차이를 시각화한다.
1인 기획/디자인/개발 프로젝트이다.

---

## 기술 스택

| 계층 | 기술 | 비고 |
|------|------|------|
| Backend API | **Spring Boot 4.x + Kotlin** | JDK 21, Gradle (Kotlin DSL) |
| Database | **MySQL** (주 데이터) + **Redis** (캐시/랭킹/실시간 투표) | |
| Frontend | **Next.js (App Router) + TypeScript** | SSR/SSG, OG 태그 처리 |
| Infra | Vercel (FE) + AWS or Railway (BE) | |
| Image/CDN | Cloudflare Images / S3 + CloudFront | |

### 주요 의존성 (Backend)

- `spring-boot-starter-data-jpa` — JPA/Hibernate
- `spring-boot-starter-security` — 인증/인가
- `spring-boot-starter-webmvc` — REST API
- `jackson-module-kotlin` — JSON 직렬화
- `mysql-connector-j` — MySQL 드라이버
- `io.jsonwebtoken:jjwt-api` / `jjwt-impl` / `jjwt-jackson` — JWT 발급/검증
- `com.google.api-client:google-api-client` — Google ID Token 검증
- `spring-boot-starter-data-redis` — Redis (실시간 집계 + Refresh Token 저장)

---

## 프로젝트 구조 (Package-by-Feature)

```
pickly/
├── PRD.md                          # 제품 요구사항 문서
├── CLAUDE.md                       # 이 파일
└── pickly/                         # Spring Boot 백엔드 (Gradle 프로젝트)
    ├── build.gradle.kts
    ├── settings.gradle.kts
    ├── src/
    │   ├── main/
    │   │   ├── kotlin/com/example/pickly/
    │   │   │   ├── PicklyApplication.kt
    │   │   │   ├── common/          # 공통 도메인(BaseEntity, SpiceLevel), 예외, 응답 래퍼
    │   │   │   │   ├── domain/      # BaseEntity, SpiceLevel
    │   │   │   │   ├── exception/   # ErrorCode, BusinessException, GlobalExceptionHandler
    │   │   │   │   ├── response/    # ApiResponse, PageResponse
    │   │   │   │   └── service/     # MessageService (i18n)
    │   │   │   ├── config/          # Redis, CORS, JPA, WebMvc, MessageConfig, UserLocaleInterceptor
    │   │   │   ├── infrastructure/  # 인프라 서비스 (Redis 등)
    │   │   │   ├── auth/            # 인증 도메인 (controller, dto, service, security, infrastructure)
    │   │   │   ├── user/            # 사용자 도메인 (controller, dto, service, domain, repository)
    │   │   │   ├── content/         # 콘텐츠 도메인 (domain: ContentType, ContentStatus)
    │   │   │   └── report/          # 신고 도메인 (domain: ReportReason, ReportStatus)
    │   │   └── resources/
    │   │       ├── application.yaml
    │   │       └── messages/        # i18n 메시지 번들 (ko, en, ja, fr, es)
    │   └── test/
    └── gradle/
```

---

## 게임 모드 (3가지)

### 1. 이상형 월드컵
- 16개 아이템, 16강 토너먼트 (총 15회 선택)
- 브래킷 시각화, 결과에 글로벌/국가별 순위 비교

### 2. 밸런스 게임
- 단일 A vs B 질문, 선택 즉시 실시간 비율 표시
- 바이럴성 가장 높음 (5초 소요)

### 3. 랭킹 투표
- N개 항목을 드래그&드롭으로 순위 매기기 (Top 3~5)
- Phase 2에서 추가 예정

---

## 데이터 모델

### User
```
user_id (UUID), provider("google"), provider_id(Google sub),
email, nickname, profile_image_url,
language, country, interests[],
spice_level, onboarding_completed(Boolean),
daily_create_count, last_create_date,
streak_count, last_active_date,
role(USER|ADMIN), banned(Boolean),
created_at
```

### ContentSet
```
set_id, type (WORLDCUP | BALANCE | RANKING),
title, category, spice_level, language,
status (PENDING | APPROVED | REJECTED),
created_by → User, created_at
```

### Item
```
item_id, set_id → ContentSet,
text, image_url (nullable), position
```

### Vote
```
vote_id, user_id → User, set_id → ContentSet,
round (nullable — BALANCE는 null),
winner_item_id → Item, loser_item_id → Item, created_at
```

### SetStats (Redis + 배치 재집계)
```
set_id, item_id, win_count, total_matchups,
controversy_score, share_count, completion_count, updated_at
```

---

## API 엔드포인트

| Method | Endpoint | 설명 | 인증 |
|--------|----------|------|------|
| POST | `/api/v1/auth/google` | Google 로그인 (신규/기존) | - |
| POST | `/api/v1/auth/refresh` | Access Token 재발급 | - |
| DELETE | `/api/v1/auth/logout` | 로그아웃 (Refresh Token 무효화) | Required |
| GET | `/api/v1/users/me` | 내 프로필 조회 | Required |
| PATCH | `/api/v1/users/me` | 내 프로필 수정 | Required |
| GET | `/api/v1/feed` | 홈 피드 조회 | Optional |
| GET | `/api/v1/sets/{id}/play` | 플레이 세션 시작 | Required |
| POST | `/api/v1/votes` | 투표 기록 | Required |
| GET | `/api/v1/sets/{id}/result` | 결과 조회 | Required |
| GET | `/api/v1/rankings` | 랭킹 조회 | Optional |
| POST | `/api/v1/sets` | UGC 생성 (하루 1회 제한) | Required |
| GET | `/api/v1/sets/my` | 내 콘텐츠 목록/통계 | Required |
| POST | `/api/v1/reports` | 신고 접수 | Required |
| GET | `/api/v1/share/{set_id}/card` | 공유 카드 OG 이미지 | - |

---

## 핵심 비즈니스 규칙

### UGC 생성
- **하루 1회 제한**: UTC 0시 기준, 모든 사용자는 하루 1개 콘텐츠만 생성 가능 (모드 무관)
- 생성 플로우: 모드 선택 → 메타 입력(제목, 카테고리, 자극도, 언어) → 아이템 입력 → 미리보기 → 정책 동의 → 제출
- 승인 플로우: 자동 필터(금칙어/NSFW) → 운영자 승인 대기열 → 승인/반려

### 실시간 투표 집계
- 투표 시 Redis `INCR`로 즉시 카운트 업데이트
- 5분 주기 배치로 PostgreSQL(MySQL) SetStats 재집계
- `controversy_score = 1 - |win_rate - 0.5| * 2` (50:50에 가까울수록 높음)

### 홈 피드 노출 로직
- **오늘의 월드컵**: 24h 참여수 + 완주율 가중 상위
- **핫한 논쟁**: controversy_score 높은 순
- **급상승**: 24h 내 투표수 급증
- **카테고리별**: 사용자 관심사 기반 개인화

### 인증 — Google 소셜 로그인

**플로우**:
1. 클라이언트: Google Sign-In → `idToken` 획득
2. 클라이언트: `POST /api/v1/auth/google { idToken }` 전송
3. 서버: Google API로 idToken 검증 → `sub`(Google UID), `email`, `name`, `picture` 추출
4. 서버: `provider="google"`, `provider_id=sub`로 User 조회
   - 없으면 → 신규 User 생성 (`is_new_user=true`)
   - 있으면 → 기존 User 조회 (`is_new_user=false`)
5. 서버: Access Token(1시간) + Refresh Token(30일) 발급
6. Refresh Token은 Redis에 저장 (키: `refresh:token:{refreshToken}` = userId, TTL 30일)

**토큰 전략**:
- Access Token: JWT, 만료 1시간, Authorization 헤더로 전달
- Refresh Token: Opaque 토큰(UUID v4), Redis 저장, 만료 30일
  - 키: `refresh:token:{refreshToken}` = userId (refreshToken으로 역방향 userId 조회 가능)
- Refresh Token Rotation: 재발급 시 기존 삭제 + 신규 발급 (탈취 감지)
- 로그아웃 시 Redis에서 Refresh Token 삭제 → 즉시 무효화

### 광고 UX 원칙
- 플레이 중간에 광고 금지 (라운드 전환 시점에만)
- 결과 화면 공유 버튼보다 위에 광고 금지
- 유저당 인터스티셜 최대 5회/일

---

## 코딩 컨벤션

### Kotlin / Spring Boot
- 패키지: Package-by-Feature 구조 — `com.example.pickly.{auth|user|content|report|common|config|infrastructure}`
- 각 도메인 패키지 내부에 `controller/`, `service/`, `domain/`, `dto/`, `repository/` 하위 패키지 사용
- 엔티티 클래스는 각 도메인의 `domain/` 패키지에 위치 (예: `user.domain.User`)
- REST Controller는 `@RestController` + `@RequestMapping("/api/v1/...")`
- DTO는 `data class`로 정의, Request/Response 분리
- 예외 처리는 `@RestControllerAdvice`에서 전역 처리
- JPA 엔티티에 `allOpen` 플러그인 적용됨 (`@Entity`, `@MappedSuperclass`, `@Embeddable`)
- 컴파일러 옵션: `-Xjsr305=strict` (null-safety)

### 네이밍 규칙
- 엔티티: PascalCase (`ContentSet`, `SetStats`)
- 테이블: snake_case (`content_set`, `set_stats`)
- API 경로: kebab-case, 복수형 (`/api/v1/sets`, `/api/v1/votes`)
- 변수/함수: camelCase
- 상수/Enum: UPPER_SNAKE_CASE (`WORLDCUP`, `BALANCE`, `RANKING`)

### 테스트
- 테스트 프레임워크: JUnit 5
- 테스트 위치: `src/test/kotlin/com/example/pickly/`
- 실행: `./gradlew test`

---

## 다국어(i18n) 지원

### 지원 언어
- 한국어 (ko, 기본), 영어 (en), 일본어 (ja), 프랑스어 (fr), 스페인어 (es)

### 언어 결정 우선순위
1. 인증된 유저 → `User.language` 필드 (DB 저장값)
2. 비인증 요청 → `Accept-Language` 헤더 파싱
3. 미감지 → 기본값 `ko`

### 아키텍처
- **Spring MessageSource** 기반: `ReloadableResourceBundleMessageSource`로 `classpath:messages/messages` 번들 로드
- **AcceptHeaderLocaleResolver**: 요청별 `Accept-Language` 헤더 → Locale 자동 결정
- **UserLocaleInterceptor**: Authorization 헤더의 JWT에서 userId 추출 → `User.language` → `LocaleContextHolder` 반영 (`/api/**` 경로)
- **MessageService**: `MessageSource` 래퍼, 현재 Locale 자동 참조 (`get(code, args)`, `getErrorMessage(errorCode)`)

### 메시지 번들 파일
- `src/main/resources/messages/messages.properties` — fallback (한국어)
- `src/main/resources/messages/messages_{locale}.properties` — 각 언어별 (ko, en, ja, fr, es)

### 메시지 키 네이밍 규칙
- 에러: `error.{ERROR_CODE}` (예: `error.COMMON_001`, `error.AUTH_001`)
- 피드 섹션 제목: `feed.{section_type_lowercase}` (예: `feed.todays_worldcup`)
- 콘텐츠 타입: `content_type.{TYPE}` (예: `content_type.WORLDCUP`)
- OG 설명: `og.description.{TYPE}` (예: `og.description.BALANCE`)
- 연령대 라벨: `age_group.{key}` (예: `age_group.under10`, `age_group.template`)

### i18n 적용 범위 (사용자 대면 런타임 텍스트만)
- `GlobalExceptionHandler` — 에러 응답 메시지
- `FeedService` — 피드 섹션 제목
- `ShareService` — OG description
- `OgImageService` — 콘텐츠 타입 배지
- `ResultService` — 연령대 라벨

### 제외 범위
- Swagger/OpenAPI 어노테이션 (`@Schema`, `@Operation`, `@Tag`) — 개발자용 문서

### 새 언어 추가 방법
1. `messages_{locale}.properties` 파일 생성 (기존 키 전부 번역)
2. `MessageConfig.kt`의 `supportedLocales`에 새 Locale 추가

---

## 빌드 & 실행

```bash
# 빌드
cd pickly && ./gradlew build

# 실행
cd pickly && ./gradlew bootRun

# 테스트
cd pickly && ./gradlew test
```

---

## 개발 로드맵 (현재: Phase 1 MVP)

### Phase 1 — MVP (8주)
- Week 1-2: 온보딩 + 홈 피드 UI, DB 스키마 + 사용자/세트 API
- Week 3-4: 월드컵 + 밸런스 플레이 UI, 투표 API + 실시간 집계
- Week 5-6: 결과화면 + 공유카드 + UGC 생성, OG이미지 + 모더레이션
- Week 7-8: 랭킹 + 광고 슬롯 + 제작자 대시보드

### Phase 1 비목표 (하지 않는 것)
- 실시간 라이브 룸 / 스트리밍
- 커뮤니티 번역, 수익 배분
- 네이티브 앱 (PWA 우선)
- 결제/구독 시스템
- 댓글/커뮤니티 기능

---

## 주의사항

- Cold Start 대응: 런칭 전 시드 콘텐츠 50~100개 선제작 필요
- 모더레이션: 텍스트 금칙어/패턴 검사, 이미지 NSFW 분류 (Phase 1 기본)
- 신고 유형: 혐오, 괴롭힘, 성적, 폭력, 정치선동, 저작권, 사칭, 개인정보
- 공유/딥링크: `/t/{set_id}?ref={share_code}` 형식, OG 이미지 동적 생성
- PRD에는 PostgreSQL로 명시되어 있으나, 현재 build.gradle.kts에는 MySQL 커넥터가 설정됨 — **MySQL 기준으로 개발**
