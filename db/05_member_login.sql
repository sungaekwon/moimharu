-- =====================================================================
-- 05_member_login.sql : 로그인 방법을 member 에서 member_login 표로 (카카오 · 구글 · 네이버, 회원 1 : 로그인 N)
-- [추가]2026.12.25권성애
--
-- ★ 한 번만 실행 (두 번째는 3)에서 "kakao_id 칸이 없음" 오류 — 이미 바뀐 것이라 괜찮음)
-- ★ [서버] 순서: 이 SQL 실행 → 바로 push (그 사이 몇 분은 옛 코드라 카카오 로그인이 안 될 수 있음)
--   [서버] docker exec -i bustour-mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < ~/moimharu/05_member_login.sql
--   [내 PC] docker exec -i moimharu-mysql-local sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < db/05_member_login.sql
-- =====================================================================

USE moimharu;

-- 1) 로그인 방법 표
CREATE TABLE IF NOT EXISTS member_login (
    member_login_id BIGINT       NOT NULL AUTO_INCREMENT,
    member_id       BIGINT       NOT NULL,
    provider        VARCHAR(10)  NOT NULL,              -- KAKAO · GOOGLE · NAVER
    provider_id     VARCHAR(100) NOT NULL,              -- 그곳의 회원 번호 (글자로)
    created_at      DATETIME(6)  NOT NULL,
    PRIMARY KEY (member_login_id),
    UNIQUE KEY uk_member_login_provider (provider, provider_id),   -- 같은 곳 같은 계정은 한 줄만
    KEY idx_member_login_member (member_id),
    -- 회원이 탈퇴(member 삭제)하면 그 회원의 로그인 방법도 같이 삭제
    CONSTRAINT fk_member_login_member FOREIGN KEY (member_id) REFERENCES member (member_id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 2) 지금까지의 카카오 회원 → member_login 으로 옮기기 (회원 번호는 그대로)
INSERT INTO member_login (member_id, provider, provider_id, created_at)
SELECT member_id, 'KAKAO', CAST(kakao_id AS CHAR), created_at FROM member;

-- 3) member 의 kakao_id 칸 삭제 (칸 하나짜리 유니크도 같이 지워짐)
ALTER TABLE member DROP COLUMN kakao_id;

-- 확인
SELECT * FROM member_login;
DESC member;
