-- =============================================================================
-- PICKLY Seed Data
-- 52 content sets: 12 WORLDCUP (16 items each) + 40 BALANCE (2 items each)
-- Categories: 연예인, 음식, 게임, 스포츠, 영화, 음악, 패션, 여행
-- Run manually: mysql -u <user> -p <db> < data-seed.sql
-- =============================================================================

-- Fixed seed user UUID: 00000000-0000-0000-0000-000000000001
SET @seed_user = UNHEX('00000000000000000000000000000001');
SET @now = NOW();

-- =============================================================================
-- Helper: Use user-defined variables for set IDs to link items
-- =============================================================================

-- =============================================
-- WORLDCUP SETS (12 sets x 16 items = 192 items)
-- =============================================

-- WC-01: 연예인 / MILD - 최고의 한국 배우 월드컵
SET @wc01 = UNHEX(REPLACE('a0000001-0001-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@wc01, 'WORLDCUP', '최고의 한국 배우 월드컵', '연예인', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);

INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('b0000001-0001-4000-8000-000000000001', '-', '')), @wc01, '송강호', NULL, 0, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-000000000002', '-', '')), @wc01, '이정재', NULL, 1, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-000000000003', '-', '')), @wc01, '마동석', NULL, 2, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-000000000004', '-', '')), @wc01, '공유', NULL, 3, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-000000000005', '-', '')), @wc01, '현빈', NULL, 4, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-000000000006', '-', '')), @wc01, '박서준', NULL, 5, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-000000000007', '-', '')), @wc01, '이병헌', NULL, 6, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-000000000008', '-', '')), @wc01, '정우성', NULL, 7, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-000000000009', '-', '')), @wc01, '조인성', NULL, 8, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-00000000000a', '-', '')), @wc01, '강동원', NULL, 9, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-00000000000b', '-', '')), @wc01, '원빈', NULL, 10, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-00000000000c', '-', '')), @wc01, '황정민', NULL, 11, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-00000000000d', '-', '')), @wc01, '유아인', NULL, 12, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-00000000000e', '-', '')), @wc01, '이도현', NULL, 13, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-00000000000f', '-', '')), @wc01, '차은우', NULL, 14, @now, @now),
(UNHEX(REPLACE('b0000001-0001-4000-8000-000000000010', '-', '')), @wc01, '김수현', NULL, 15, @now, @now);

-- WC-02: 음식 / MILD - 한국인이 가장 좋아하는 음식 월드컵
SET @wc02 = UNHEX(REPLACE('a0000001-0002-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@wc02, 'WORLDCUP', '한국인이 가장 좋아하는 음식 월드컵', '음식', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);

INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('b0000002-0001-4000-8000-000000000001', '-', '')), @wc02, '김치찌개', NULL, 0, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-000000000002', '-', '')), @wc02, '삼겹살', NULL, 1, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-000000000003', '-', '')), @wc02, '치킨', NULL, 2, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-000000000004', '-', '')), @wc02, '떡볶이', NULL, 3, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-000000000005', '-', '')), @wc02, '비빔밥', NULL, 4, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-000000000006', '-', '')), @wc02, '불고기', NULL, 5, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-000000000007', '-', '')), @wc02, '라면', NULL, 6, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-000000000008', '-', '')), @wc02, '냉면', NULL, 7, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-000000000009', '-', '')), @wc02, '족발', NULL, 8, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-00000000000a', '-', '')), @wc02, '피자', NULL, 9, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-00000000000b', '-', '')), @wc02, '초밥', NULL, 10, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-00000000000c', '-', '')), @wc02, '짜장면', NULL, 11, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-00000000000d', '-', '')), @wc02, '김밥', NULL, 12, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-00000000000e', '-', '')), @wc02, '순두부찌개', NULL, 13, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-00000000000f', '-', '')), @wc02, '갈비탕', NULL, 14, @now, @now),
(UNHEX(REPLACE('b0000002-0001-4000-8000-000000000010', '-', '')), @wc02, '돈까스', NULL, 15, @now, @now);

-- WC-03: 게임 / MEDIUM - 역대 최고의 게임 월드컵
SET @wc03 = UNHEX(REPLACE('a0000001-0003-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@wc03, 'WORLDCUP', '역대 최고의 게임 월드컵', '게임', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);

INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('b0000003-0001-4000-8000-000000000001', '-', '')), @wc03, '리그 오브 레전드', NULL, 0, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-000000000002', '-', '')), @wc03, '메이플스토리', NULL, 1, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-000000000003', '-', '')), @wc03, '오버워치', NULL, 2, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-000000000004', '-', '')), @wc03, '배틀그라운드', NULL, 3, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-000000000005', '-', '')), @wc03, '마인크래프트', NULL, 4, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-000000000006', '-', '')), @wc03, '발로란트', NULL, 5, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-000000000007', '-', '')), @wc03, '젤다의 전설', NULL, 6, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-000000000008', '-', '')), @wc03, 'GTA V', NULL, 7, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-000000000009', '-', '')), @wc03, '엘든 링', NULL, 8, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-00000000000a', '-', '')), @wc03, '스타크래프트', NULL, 9, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-00000000000b', '-', '')), @wc03, '디아블로', NULL, 10, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-00000000000c', '-', '')), @wc03, '피파 온라인', NULL, 11, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-00000000000d', '-', '')), @wc03, '동물의 숲', NULL, 12, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-00000000000e', '-', '')), @wc03, '원신', NULL, 13, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-00000000000f', '-', '')), @wc03, '로스트아크', NULL, 14, @now, @now),
(UNHEX(REPLACE('b0000003-0001-4000-8000-000000000010', '-', '')), @wc03, '포켓몬스터', NULL, 15, @now, @now);

-- WC-04: 스포츠 / MILD - 최고의 축구 선수 월드컵
SET @wc04 = UNHEX(REPLACE('a0000001-0004-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@wc04, 'WORLDCUP', '최고의 축구 선수 월드컵', '스포츠', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);

INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('b0000004-0001-4000-8000-000000000001', '-', '')), @wc04, '손흥민', NULL, 0, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-000000000002', '-', '')), @wc04, '메시', NULL, 1, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-000000000003', '-', '')), @wc04, '호날두', NULL, 2, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-000000000004', '-', '')), @wc04, '음바페', NULL, 3, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-000000000005', '-', '')), @wc04, '네이마르', NULL, 4, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-000000000006', '-', '')), @wc04, '홀란드', NULL, 5, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-000000000007', '-', '')), @wc04, '박지성', NULL, 6, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-000000000008', '-', '')), @wc04, '이강인', NULL, 7, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-000000000009', '-', '')), @wc04, '데 브라위너', NULL, 8, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-00000000000a', '-', '')), @wc04, '살라', NULL, 9, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-00000000000b', '-', '')), @wc04, '벨링엄', NULL, 10, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-00000000000c', '-', '')), @wc04, '비니시우스', NULL, 11, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-00000000000d', '-', '')), @wc04, '차범근', NULL, 12, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-00000000000e', '-', '')), @wc04, '지단', NULL, 13, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-00000000000f', '-', '')), @wc04, '호나우지뉴', NULL, 14, @now, @now),
(UNHEX(REPLACE('b0000004-0001-4000-8000-000000000010', '-', '')), @wc04, '베컴', NULL, 15, @now, @now);

-- WC-05: 영화 / MEDIUM - 한국 영화 명작 월드컵
SET @wc05 = UNHEX(REPLACE('a0000001-0005-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@wc05, 'WORLDCUP', '한국 영화 명작 월드컵', '영화', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);

INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('b0000005-0001-4000-8000-000000000001', '-', '')), @wc05, '기생충', NULL, 0, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-000000000002', '-', '')), @wc05, '올드보이', NULL, 1, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-000000000003', '-', '')), @wc05, '부산행', NULL, 2, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-000000000004', '-', '')), @wc05, '아저씨', NULL, 3, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-000000000005', '-', '')), @wc05, '범죄와의 전쟁', NULL, 4, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-000000000006', '-', '')), @wc05, '살인의 추억', NULL, 5, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-000000000007', '-', '')), @wc05, '광해', NULL, 6, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-000000000008', '-', '')), @wc05, '택시운전사', NULL, 7, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-000000000009', '-', '')), @wc05, '신세계', NULL, 8, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-00000000000a', '-', '')), @wc05, '변호인', NULL, 9, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-00000000000b', '-', '')), @wc05, '베테랑', NULL, 10, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-00000000000c', '-', '')), @wc05, '괴물', NULL, 11, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-00000000000d', '-', '')), @wc05, '내부자들', NULL, 12, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-00000000000e', '-', '')), @wc05, '국제시장', NULL, 13, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-00000000000f', '-', '')), @wc05, '타짜', NULL, 14, @now, @now),
(UNHEX(REPLACE('b0000005-0001-4000-8000-000000000010', '-', '')), @wc05, '7번방의 선물', NULL, 15, @now, @now);

-- WC-06: 음악 / MILD - K-POP 아이돌 그룹 월드컵
SET @wc06 = UNHEX(REPLACE('a0000001-0006-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@wc06, 'WORLDCUP', 'K-POP 아이돌 그룹 월드컵', '음악', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);

INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('b0000006-0001-4000-8000-000000000001', '-', '')), @wc06, 'BTS', NULL, 0, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-000000000002', '-', '')), @wc06, 'BLACKPINK', NULL, 1, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-000000000003', '-', '')), @wc06, 'NewJeans', NULL, 2, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-000000000004', '-', '')), @wc06, 'aespa', NULL, 3, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-000000000005', '-', '')), @wc06, 'SEVENTEEN', NULL, 4, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-000000000006', '-', '')), @wc06, 'Stray Kids', NULL, 5, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-000000000007', '-', '')), @wc06, 'TWICE', NULL, 6, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-000000000008', '-', '')), @wc06, 'EXO', NULL, 7, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-000000000009', '-', '')), @wc06, 'IVE', NULL, 8, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-00000000000a', '-', '')), @wc06, 'LE SSERAFIM', NULL, 9, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-00000000000b', '-', '')), @wc06, 'NCT', NULL, 10, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-00000000000c', '-', '')), @wc06, 'Red Velvet', NULL, 11, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-00000000000d', '-', '')), @wc06, 'GOT7', NULL, 12, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-00000000000e', '-', '')), @wc06, 'ITZY', NULL, 13, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-00000000000f', '-', '')), @wc06, 'TXT', NULL, 14, @now, @now),
(UNHEX(REPLACE('b0000006-0001-4000-8000-000000000010', '-', '')), @wc06, 'ATEEZ', NULL, 15, @now, @now);

-- WC-07: 패션 / MEDIUM - 패션 브랜드 월드컵
SET @wc07 = UNHEX(REPLACE('a0000001-0007-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@wc07, 'WORLDCUP', '패션 브랜드 월드컵', '패션', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);

INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('b0000007-0001-4000-8000-000000000001', '-', '')), @wc07, '나이키', NULL, 0, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-000000000002', '-', '')), @wc07, '아디다스', NULL, 1, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-000000000003', '-', '')), @wc07, '구찌', NULL, 2, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-000000000004', '-', '')), @wc07, '루이비통', NULL, 3, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-000000000005', '-', '')), @wc07, '샤넬', NULL, 4, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-000000000006', '-', '')), @wc07, '뉴발란스', NULL, 5, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-000000000007', '-', '')), @wc07, '유니클로', NULL, 6, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-000000000008', '-', '')), @wc07, '자라', NULL, 7, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-000000000009', '-', '')), @wc07, '무신사 스탠다드', NULL, 8, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-00000000000a', '-', '')), @wc07, '디올', NULL, 9, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-00000000000b', '-', '')), @wc07, '프라다', NULL, 10, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-00000000000c', '-', '')), @wc07, '버버리', NULL, 11, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-00000000000d', '-', '')), @wc07, '컨버스', NULL, 12, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-00000000000e', '-', '')), @wc07, '반스', NULL, 13, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-00000000000f', '-', '')), @wc07, '스톤아일랜드', NULL, 14, @now, @now),
(UNHEX(REPLACE('b0000007-0001-4000-8000-000000000010', '-', '')), @wc07, '커버낫', NULL, 15, @now, @now);

-- WC-08: 여행 / HOT - 해외여행 가고 싶은 나라 월드컵
SET @wc08 = UNHEX(REPLACE('a0000001-0008-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@wc08, 'WORLDCUP', '해외여행 가고 싶은 나라 월드컵', '여행', 'HOT', 'ko', 'APPROVED', @seed_user, @now, @now);

INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('b0000008-0001-4000-8000-000000000001', '-', '')), @wc08, '일본', NULL, 0, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-000000000002', '-', '')), @wc08, '미국', NULL, 1, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-000000000003', '-', '')), @wc08, '프랑스', NULL, 2, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-000000000004', '-', '')), @wc08, '이탈리아', NULL, 3, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-000000000005', '-', '')), @wc08, '태국', NULL, 4, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-000000000006', '-', '')), @wc08, '영국', NULL, 5, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-000000000007', '-', '')), @wc08, '스페인', NULL, 6, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-000000000008', '-', '')), @wc08, '호주', NULL, 7, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-000000000009', '-', '')), @wc08, '스위스', NULL, 8, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-00000000000a', '-', '')), @wc08, '베트남', NULL, 9, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-00000000000b', '-', '')), @wc08, '그리스', NULL, 10, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-00000000000c', '-', '')), @wc08, '뉴질랜드', NULL, 11, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-00000000000d', '-', '')), @wc08, '캐나다', NULL, 12, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-00000000000e', '-', '')), @wc08, '터키', NULL, 13, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-00000000000f', '-', '')), @wc08, '멕시코', NULL, 14, @now, @now),
(UNHEX(REPLACE('b0000008-0001-4000-8000-000000000010', '-', '')), @wc08, '독일', NULL, 15, @now, @now);

-- WC-09: 연예인 / MEDIUM - 최고의 한국 여배우 월드컵
SET @wc09 = UNHEX(REPLACE('a0000001-0009-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@wc09, 'WORLDCUP', '최고의 한국 여배우 월드컵', '연예인', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);

INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('b0000009-0001-4000-8000-000000000001', '-', '')), @wc09, '김태리', NULL, 0, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-000000000002', '-', '')), @wc09, '전지현', NULL, 1, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-000000000003', '-', '')), @wc09, '손예진', NULL, 2, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-000000000004', '-', '')), @wc09, '한소희', NULL, 3, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-000000000005', '-', '')), @wc09, '수지', NULL, 4, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-000000000006', '-', '')), @wc09, '김고은', NULL, 5, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-000000000007', '-', '')), @wc09, '송혜교', NULL, 6, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-000000000008', '-', '')), @wc09, '한효주', NULL, 7, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-000000000009', '-', '')), @wc09, '이영애', NULL, 8, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-00000000000a', '-', '')), @wc09, '김지원', NULL, 9, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-00000000000b', '-', '')), @wc09, '박은빈', NULL, 10, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-00000000000c', '-', '')), @wc09, '전여빈', NULL, 11, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-00000000000d', '-', '')), @wc09, '문가영', NULL, 12, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-00000000000e', '-', '')), @wc09, '아이유', NULL, 13, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-00000000000f', '-', '')), @wc09, '배두나', NULL, 14, @now, @now),
(UNHEX(REPLACE('b0000009-0001-4000-8000-000000000010', '-', '')), @wc09, '김다미', NULL, 15, @now, @now);

-- WC-10: 음식 / HOT - 야식 월드컵
SET @wc10 = UNHEX(REPLACE('a0000001-000a-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@wc10, 'WORLDCUP', '야식 월드컵', '음식', 'HOT', 'ko', 'APPROVED', @seed_user, @now, @now);

INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('b000000a-0001-4000-8000-000000000001', '-', '')), @wc10, '치킨', NULL, 0, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-000000000002', '-', '')), @wc10, '족발', NULL, 1, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-000000000003', '-', '')), @wc10, '피자', NULL, 2, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-000000000004', '-', '')), @wc10, '떡볶이', NULL, 3, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-000000000005', '-', '')), @wc10, '라면', NULL, 4, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-000000000006', '-', '')), @wc10, '보쌈', NULL, 5, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-000000000007', '-', '')), @wc10, '곱창', NULL, 6, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-000000000008', '-', '')), @wc10, '햄버거', NULL, 7, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-000000000009', '-', '')), @wc10, '타코야끼', NULL, 8, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-00000000000a', '-', '')), @wc10, '순대', NULL, 9, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-00000000000b', '-', '')), @wc10, '마라탕', NULL, 10, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-00000000000c', '-', '')), @wc10, '닭발', NULL, 11, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-00000000000d', '-', '')), @wc10, '감자튀김', NULL, 12, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-00000000000e', '-', '')), @wc10, '짜파게티', NULL, 13, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-00000000000f', '-', '')), @wc10, '만두', NULL, 14, @now, @now),
(UNHEX(REPLACE('b000000a-0001-4000-8000-000000000010', '-', '')), @wc10, '핫도그', NULL, 15, @now, @now);

-- WC-11: 영화 / HOT - 마블 히어로 월드컵
SET @wc11 = UNHEX(REPLACE('a0000001-000b-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@wc11, 'WORLDCUP', '마블 히어로 월드컵', '영화', 'HOT', 'ko', 'APPROVED', @seed_user, @now, @now);

INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('b000000b-0001-4000-8000-000000000001', '-', '')), @wc11, '아이언맨', NULL, 0, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-000000000002', '-', '')), @wc11, '스파이더맨', NULL, 1, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-000000000003', '-', '')), @wc11, '토르', NULL, 2, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-000000000004', '-', '')), @wc11, '캡틴 아메리카', NULL, 3, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-000000000005', '-', '')), @wc11, '블랙 팬서', NULL, 4, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-000000000006', '-', '')), @wc11, '닥터 스트레인지', NULL, 5, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-000000000007', '-', '')), @wc11, '헐크', NULL, 6, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-000000000008', '-', '')), @wc11, '블랙 위도우', NULL, 7, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-000000000009', '-', '')), @wc11, '호크아이', NULL, 8, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-00000000000a', '-', '')), @wc11, '완다', NULL, 9, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-00000000000b', '-', '')), @wc11, '비전', NULL, 10, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-00000000000c', '-', '')), @wc11, '앤트맨', NULL, 11, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-00000000000d', '-', '')), @wc11, '가디언즈 오브 갤럭시', NULL, 12, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-00000000000e', '-', '')), @wc11, '로키', NULL, 13, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-00000000000f', '-', '')), @wc11, '데드풀', NULL, 14, @now, @now),
(UNHEX(REPLACE('b000000b-0001-4000-8000-000000000010', '-', '')), @wc11, '울버린', NULL, 15, @now, @now);

-- WC-12: 게임 / MILD - 닌텐도 게임 월드컵
SET @wc12 = UNHEX(REPLACE('a0000001-000c-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@wc12, 'WORLDCUP', '닌텐도 게임 월드컵', '게임', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);

INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('b000000c-0001-4000-8000-000000000001', '-', '')), @wc12, '젤다의 전설: 왕국의 눈물', NULL, 0, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-000000000002', '-', '')), @wc12, '슈퍼 마리오 오디세이', NULL, 1, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-000000000003', '-', '')), @wc12, '동물의 숲', NULL, 2, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-000000000004', '-', '')), @wc12, '스플래툰 3', NULL, 3, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-000000000005', '-', '')), @wc12, '포켓몬 스칼렛/바이올렛', NULL, 4, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-000000000006', '-', '')), @wc12, '마리오 카트 8', NULL, 5, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-000000000007', '-', '')), @wc12, '대난투 스매시 브라더스', NULL, 6, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-000000000008', '-', '')), @wc12, '파이어 엠블렘', NULL, 7, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-000000000009', '-', '')), @wc12, '메트로이드 드레드', NULL, 8, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-00000000000a', '-', '')), @wc12, '링 피트 어드벤처', NULL, 9, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-00000000000b', '-', '')), @wc12, '커비', NULL, 10, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-00000000000c', '-', '')), @wc12, '피크민 4', NULL, 11, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-00000000000d', '-', '')), @wc12, '마리오 파티', NULL, 12, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-00000000000e', '-', '')), @wc12, '제노블레이드 크로니클스', NULL, 13, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-00000000000f', '-', '')), @wc12, '루이지 맨션', NULL, 14, @now, @now),
(UNHEX(REPLACE('b000000c-0001-4000-8000-000000000010', '-', '')), @wc12, '베요네타', NULL, 15, @now, @now);


-- =============================================
-- BALANCE SETS (40 sets x 2 items = 80 items)
-- =============================================

-- BL-01: 음식 / MILD
SET @bl01 = UNHEX(REPLACE('a0000002-0001-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl01, 'BALANCE', '치킨 vs 피자', '음식', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000001-0001-4000-8000-000000000001', '-', '')), @bl01, '치킨', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000001-0001-4000-8000-000000000002', '-', '')), @bl01, '피자', NULL, 1, @now, @now);

-- BL-02: 음식 / MILD
SET @bl02 = UNHEX(REPLACE('a0000002-0002-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl02, 'BALANCE', '짜장면 vs 짬뽕', '음식', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000002-0001-4000-8000-000000000001', '-', '')), @bl02, '짜장면', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000002-0001-4000-8000-000000000002', '-', '')), @bl02, '짬뽕', NULL, 1, @now, @now);

-- BL-03: 음식 / MEDIUM
SET @bl03 = UNHEX(REPLACE('a0000002-0003-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl03, 'BALANCE', '민초 vs 반민초', '음식', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000003-0001-4000-8000-000000000001', '-', '')), @bl03, '민초 좋아!', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000003-0001-4000-8000-000000000002', '-', '')), @bl03, '민초는 치약 맛!', NULL, 1, @now, @now);

-- BL-04: 음식 / HOT
SET @bl04 = UNHEX(REPLACE('a0000002-0004-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl04, 'BALANCE', '부먹 vs 찍먹', '음식', 'HOT', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000004-0001-4000-8000-000000000001', '-', '')), @bl04, '부어 먹기 (부먹)', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000004-0001-4000-8000-000000000002', '-', '')), @bl04, '찍어 먹기 (찍먹)', NULL, 1, @now, @now);

-- BL-05: 음식 / MEDIUM
SET @bl05 = UNHEX(REPLACE('a0000002-0005-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl05, 'BALANCE', '곱창 vs 대창', '음식', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000005-0001-4000-8000-000000000001', '-', '')), @bl05, '곱창파', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000005-0001-4000-8000-000000000002', '-', '')), @bl05, '대창파', NULL, 1, @now, @now);

-- BL-06: 연예인 / MILD
SET @bl06 = UNHEX(REPLACE('a0000002-0006-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl06, 'BALANCE', 'BTS vs BLACKPINK', '연예인', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000006-0001-4000-8000-000000000001', '-', '')), @bl06, 'BTS', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000006-0001-4000-8000-000000000002', '-', '')), @bl06, 'BLACKPINK', NULL, 1, @now, @now);

-- BL-07: 연예인 / MEDIUM
SET @bl07 = UNHEX(REPLACE('a0000002-0007-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl07, 'BALANCE', '공유 vs 현빈, 같이 카페 가고 싶은 사람?', '연예인', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000007-0001-4000-8000-000000000001', '-', '')), @bl07, '공유', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000007-0001-4000-8000-000000000002', '-', '')), @bl07, '현빈', NULL, 1, @now, @now);

-- BL-08: 연예인 / HOT
SET @bl08 = UNHEX(REPLACE('a0000002-0008-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl08, 'BALANCE', '아이유 vs 태연, 노래 더 잘하는 사람은?', '연예인', 'HOT', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000008-0001-4000-8000-000000000001', '-', '')), @bl08, '아이유', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000008-0001-4000-8000-000000000002', '-', '')), @bl08, '태연', NULL, 1, @now, @now);

-- BL-09: 연예인 / MILD
SET @bl09 = UNHEX(REPLACE('a0000002-0009-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl09, 'BALANCE', '김태리 vs 김다미', '연예인', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000009-0001-4000-8000-000000000001', '-', '')), @bl09, '김태리', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000009-0001-4000-8000-000000000002', '-', '')), @bl09, '김다미', NULL, 1, @now, @now);

-- BL-10: 연예인 / MEDIUM
SET @bl10 = UNHEX(REPLACE('a0000002-000a-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl10, 'BALANCE', '송강호 vs 황정민, 연기의 신은?', '연예인', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c000000a-0001-4000-8000-000000000001', '-', '')), @bl10, '송강호', NULL, 0, @now, @now),
(UNHEX(REPLACE('c000000a-0001-4000-8000-000000000002', '-', '')), @bl10, '황정민', NULL, 1, @now, @now);

-- BL-11: 게임 / MILD
SET @bl11 = UNHEX(REPLACE('a0000002-000b-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl11, 'BALANCE', 'PC 게임 vs 콘솔 게임', '게임', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c000000b-0001-4000-8000-000000000001', '-', '')), @bl11, 'PC 게임', NULL, 0, @now, @now),
(UNHEX(REPLACE('c000000b-0001-4000-8000-000000000002', '-', '')), @bl11, '콘솔 게임', NULL, 1, @now, @now);

-- BL-12: 게임 / MEDIUM
SET @bl12 = UNHEX(REPLACE('a0000002-000c-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl12, 'BALANCE', 'LOL vs 발로란트', '게임', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c000000c-0001-4000-8000-000000000001', '-', '')), @bl12, '리그 오브 레전드', NULL, 0, @now, @now),
(UNHEX(REPLACE('c000000c-0001-4000-8000-000000000002', '-', '')), @bl12, '발로란트', NULL, 1, @now, @now);

-- BL-13: 게임 / HOT
SET @bl13 = UNHEX(REPLACE('a0000002-000d-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl13, 'BALANCE', '플레이스테이션 vs 닌텐도 스위치', '게임', 'HOT', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c000000d-0001-4000-8000-000000000001', '-', '')), @bl13, '플레이스테이션', NULL, 0, @now, @now),
(UNHEX(REPLACE('c000000d-0001-4000-8000-000000000002', '-', '')), @bl13, '닌텐도 스위치', NULL, 1, @now, @now);

-- BL-14: 게임 / MILD
SET @bl14 = UNHEX(REPLACE('a0000002-000e-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl14, 'BALANCE', '싱글 플레이 vs 멀티 플레이', '게임', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c000000e-0001-4000-8000-000000000001', '-', '')), @bl14, '혼자 즐기는 싱글 플레이', NULL, 0, @now, @now),
(UNHEX(REPLACE('c000000e-0001-4000-8000-000000000002', '-', '')), @bl14, '친구랑 하는 멀티 플레이', NULL, 1, @now, @now);

-- BL-15: 게임 / MEDIUM
SET @bl15 = UNHEX(REPLACE('a0000002-000f-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl15, 'BALANCE', '메이플스토리 vs 로스트아크', '게임', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c000000f-0001-4000-8000-000000000001', '-', '')), @bl15, '메이플스토리', NULL, 0, @now, @now),
(UNHEX(REPLACE('c000000f-0001-4000-8000-000000000002', '-', '')), @bl15, '로스트아크', NULL, 1, @now, @now);

-- BL-16: 스포츠 / MILD
SET @bl16 = UNHEX(REPLACE('a0000002-0010-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl16, 'BALANCE', '야구 vs 축구', '스포츠', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000010-0001-4000-8000-000000000001', '-', '')), @bl16, '야구', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000010-0001-4000-8000-000000000002', '-', '')), @bl16, '축구', NULL, 1, @now, @now);

-- BL-17: 스포츠 / MEDIUM
SET @bl17 = UNHEX(REPLACE('a0000002-0011-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl17, 'BALANCE', '메시 vs 호날두, 진짜 GOAT는?', '스포츠', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000011-0001-4000-8000-000000000001', '-', '')), @bl17, '메시', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000011-0001-4000-8000-000000000002', '-', '')), @bl17, '호날두', NULL, 1, @now, @now);

-- BL-18: 스포츠 / HOT
SET @bl18 = UNHEX(REPLACE('a0000002-0012-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl18, 'BALANCE', '직관 vs 집관', '스포츠', 'HOT', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000012-0001-4000-8000-000000000001', '-', '')), @bl18, '경기장 직관', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000012-0001-4000-8000-000000000002', '-', '')), @bl18, '집에서 편하게 집관', NULL, 1, @now, @now);

-- BL-19: 스포츠 / MILD
SET @bl19 = UNHEX(REPLACE('a0000002-0013-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl19, 'BALANCE', '수영 vs 러닝, 어떤 운동이 더 좋아?', '스포츠', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000013-0001-4000-8000-000000000001', '-', '')), @bl19, '수영', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000013-0001-4000-8000-000000000002', '-', '')), @bl19, '러닝', NULL, 1, @now, @now);

-- BL-20: 스포츠 / MEDIUM
SET @bl20 = UNHEX(REPLACE('a0000002-0014-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl20, 'BALANCE', 'EPL vs 라리가', '스포츠', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000014-0001-4000-8000-000000000001', '-', '')), @bl20, '잉글리시 프리미어리그', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000014-0001-4000-8000-000000000002', '-', '')), @bl20, '스페인 라리가', NULL, 1, @now, @now);

-- BL-21: 영화 / MILD
SET @bl21 = UNHEX(REPLACE('a0000002-0015-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl21, 'BALANCE', '영화관 vs 넷플릭스', '영화', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000015-0001-4000-8000-000000000001', '-', '')), @bl21, '영화관에서 보기', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000015-0001-4000-8000-000000000002', '-', '')), @bl21, '넷플릭스로 집에서 보기', NULL, 1, @now, @now);

-- BL-22: 영화 / MEDIUM
SET @bl22 = UNHEX(REPLACE('a0000002-0016-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl22, 'BALANCE', '기생충 vs 올드보이, 한국 영화 GOAT는?', '영화', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000016-0001-4000-8000-000000000001', '-', '')), @bl22, '기생충', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000016-0001-4000-8000-000000000002', '-', '')), @bl22, '올드보이', NULL, 1, @now, @now);

-- BL-23: 영화 / HOT
SET @bl23 = UNHEX(REPLACE('a0000002-0017-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl23, 'BALANCE', '마블 vs DC', '영화', 'HOT', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000017-0001-4000-8000-000000000001', '-', '')), @bl23, '마블 시네마틱 유니버스', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000017-0001-4000-8000-000000000002', '-', '')), @bl23, 'DC 유니버스', NULL, 1, @now, @now);

-- BL-24: 영화 / MILD
SET @bl24 = UNHEX(REPLACE('a0000002-0018-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl24, 'BALANCE', '해리포터 vs 반지의 제왕', '영화', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000018-0001-4000-8000-000000000001', '-', '')), @bl24, '해리포터', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000018-0001-4000-8000-000000000002', '-', '')), @bl24, '반지의 제왕', NULL, 1, @now, @now);

-- BL-25: 영화 / MEDIUM
SET @bl25 = UNHEX(REPLACE('a0000002-0019-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl25, 'BALANCE', '공포 영화 vs 로맨스 영화', '영화', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000019-0001-4000-8000-000000000001', '-', '')), @bl25, '공포 영화', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000019-0001-4000-8000-000000000002', '-', '')), @bl25, '로맨스 영화', NULL, 1, @now, @now);

-- BL-26: 음악 / MILD
SET @bl26 = UNHEX(REPLACE('a0000002-001a-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl26, 'BALANCE', '발라드 vs 힙합', '음악', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c000001a-0001-4000-8000-000000000001', '-', '')), @bl26, '발라드', NULL, 0, @now, @now),
(UNHEX(REPLACE('c000001a-0001-4000-8000-000000000002', '-', '')), @bl26, '힙합', NULL, 1, @now, @now);

-- BL-27: 음악 / MEDIUM
SET @bl27 = UNHEX(REPLACE('a0000002-001b-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl27, 'BALANCE', '노래방 vs 클럽', '음악', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c000001b-0001-4000-8000-000000000001', '-', '')), @bl27, '노래방에서 노래 부르기', NULL, 0, @now, @now),
(UNHEX(REPLACE('c000001b-0001-4000-8000-000000000002', '-', '')), @bl27, '클럽에서 춤추기', NULL, 1, @now, @now);

-- BL-28: 음악 / HOT
SET @bl28 = UNHEX(REPLACE('a0000002-001c-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl28, 'BALANCE', '멜론 vs 스포티파이', '음악', 'HOT', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c000001c-0001-4000-8000-000000000001', '-', '')), @bl28, '멜론', NULL, 0, @now, @now),
(UNHEX(REPLACE('c000001c-0001-4000-8000-000000000002', '-', '')), @bl28, '스포티파이', NULL, 1, @now, @now);

-- BL-29: 음악 / MILD
SET @bl29 = UNHEX(REPLACE('a0000002-001d-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl29, 'BALANCE', '콘서트 vs 페스티벌', '음악', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c000001d-0001-4000-8000-000000000001', '-', '')), @bl29, '아티스트 단독 콘서트', NULL, 0, @now, @now),
(UNHEX(REPLACE('c000001d-0001-4000-8000-000000000002', '-', '')), @bl29, '여러 팀 나오는 페스티벌', NULL, 1, @now, @now);

-- BL-30: 음악 / MEDIUM
SET @bl30 = UNHEX(REPLACE('a0000002-001e-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl30, 'BALANCE', '이어폰 vs 헤드폰', '음악', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c000001e-0001-4000-8000-000000000001', '-', '')), @bl30, '이어폰', NULL, 0, @now, @now),
(UNHEX(REPLACE('c000001e-0001-4000-8000-000000000002', '-', '')), @bl30, '헤드폰', NULL, 1, @now, @now);

-- BL-31: 패션 / MILD
SET @bl31 = UNHEX(REPLACE('a0000002-001f-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl31, 'BALANCE', '운동화 vs 구두', '패션', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c000001f-0001-4000-8000-000000000001', '-', '')), @bl31, '편한 운동화', NULL, 0, @now, @now),
(UNHEX(REPLACE('c000001f-0001-4000-8000-000000000002', '-', '')), @bl31, '멋진 구두', NULL, 1, @now, @now);

-- BL-32: 패션 / MEDIUM
SET @bl32 = UNHEX(REPLACE('a0000002-0020-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl32, 'BALANCE', '오버핏 vs 슬림핏', '패션', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000020-0001-4000-8000-000000000001', '-', '')), @bl32, '넉넉한 오버핏', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000020-0001-4000-8000-000000000002', '-', '')), @bl32, '딱 맞는 슬림핏', NULL, 1, @now, @now);

-- BL-33: 패션 / HOT
SET @bl33 = UNHEX(REPLACE('a0000002-0021-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl33, 'BALANCE', '명품 하나 vs 가성비 여러 개', '패션', 'HOT', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000021-0001-4000-8000-000000000001', '-', '')), @bl33, '명품 한 벌 사기', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000021-0001-4000-8000-000000000002', '-', '')), @bl33, '가성비 옷 여러 벌 사기', NULL, 1, @now, @now);

-- BL-34: 패션 / MILD
SET @bl34 = UNHEX(REPLACE('a0000002-0022-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl34, 'BALANCE', '모자 vs 선글라스', '패션', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000022-0001-4000-8000-000000000001', '-', '')), @bl34, '모자 착용', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000022-0001-4000-8000-000000000002', '-', '')), @bl34, '선글라스 착용', NULL, 1, @now, @now);

-- BL-35: 패션 / MEDIUM
SET @bl35 = UNHEX(REPLACE('a0000002-0023-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl35, 'BALANCE', '온라인 쇼핑 vs 오프라인 쇼핑', '패션', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000023-0001-4000-8000-000000000001', '-', '')), @bl35, '온라인 쇼핑', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000023-0001-4000-8000-000000000002', '-', '')), @bl35, '오프라인 매장 쇼핑', NULL, 1, @now, @now);

-- BL-36: 여행 / MILD
SET @bl36 = UNHEX(REPLACE('a0000002-0024-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl36, 'BALANCE', '바다 vs 산', '여행', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000024-0001-4000-8000-000000000001', '-', '')), @bl36, '바다 여행', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000024-0001-4000-8000-000000000002', '-', '')), @bl36, '산 여행', NULL, 1, @now, @now);

-- BL-37: 여행 / MEDIUM
SET @bl37 = UNHEX(REPLACE('a0000002-0025-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl37, 'BALANCE', '자유 여행 vs 패키지 여행', '여행', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000025-0001-4000-8000-000000000001', '-', '')), @bl37, '자유 여행', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000025-0001-4000-8000-000000000002', '-', '')), @bl37, '패키지 여행', NULL, 1, @now, @now);

-- BL-38: 여행 / HOT
SET @bl38 = UNHEX(REPLACE('a0000002-0026-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl38, 'BALANCE', '혼자 여행 vs 같이 여행', '여행', 'HOT', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000026-0001-4000-8000-000000000001', '-', '')), @bl38, '혼자 떠나는 여행', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000026-0001-4000-8000-000000000002', '-', '')), @bl38, '친구/연인과 함께 여행', NULL, 1, @now, @now);

-- BL-39: 여행 / MILD
SET @bl39 = UNHEX(REPLACE('a0000002-0027-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl39, 'BALANCE', '호텔 vs 에어비앤비', '여행', 'MILD', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000027-0001-4000-8000-000000000001', '-', '')), @bl39, '호텔 숙박', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000027-0001-4000-8000-000000000002', '-', '')), @bl39, '에어비앤비 숙소', NULL, 1, @now, @now);

-- BL-40: 여행 / MEDIUM
SET @bl40 = UNHEX(REPLACE('a0000002-0028-4000-8000-000000000001', '-', ''));
INSERT INTO content_set (set_id, type, title, category, spice_level, language, status, created_by, created_at, updated_at)
VALUES (@bl40, 'BALANCE', '국내 여행 vs 해외 여행', '여행', 'MEDIUM', 'ko', 'APPROVED', @seed_user, @now, @now);
INSERT INTO item (item_id, set_id, text, image_url, position, created_at, updated_at) VALUES
(UNHEX(REPLACE('c0000028-0001-4000-8000-000000000001', '-', '')), @bl40, '국내 여행', NULL, 0, @now, @now),
(UNHEX(REPLACE('c0000028-0001-4000-8000-000000000002', '-', '')), @bl40, '해외 여행', NULL, 1, @now, @now);
