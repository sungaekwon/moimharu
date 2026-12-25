-- =====================================================================
-- 04_club.sql : 모임 테이블 3개 (남은 일 8번 2-2 모임 · 종류)
-- [추가]2026.12.25권성애
--
-- ★ 03 다음에 실행 (member 표가 먼저 있어야 외래키를 걸 수 있음). IF NOT EXISTS 라 다시 실행해도 됨
--   [서버] docker exec -i bustour-mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < ~/moimharu/04_club.sql
--   [내 PC] docker exec -i moimharu-mysql-local sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < db/04_club.sql
--          (내 PC 도 스프링부트를 켜기 전에 실행 → JPA 가 만드는 대신 서버와 똑같은 외래키 · 이름으로)
-- =====================================================================

USE moimharu;

-- 모임 (모임 하나당 한 줄)
CREATE TABLE IF NOT EXISTS club (
    club_id      BIGINT       NOT NULL AUTO_INCREMENT,
    leader_id    BIGINT       NOT NULL,                -- 모임장 (member.member_id)
    name         VARCHAR(30)  NOT NULL,
    club_type    VARCHAR(20)  NOT NULL,                -- WORKOUT · STUDY · HOBBY · MEAL · VOLUNTEER · ETC
    description  VARCHAR(200) NULL,
    invite_code  VARCHAR(30)  NOT NULL,                -- 초대 링크 무작위 코드 (9번)
    created_at   DATETIME(6)  NOT NULL,
    PRIMARY KEY (club_id),
    UNIQUE KEY uk_club_leader_name (leader_id, name),  -- 같은 모임장 같은 이름 금지
    UNIQUE KEY uk_club_invite_code (invite_code),
    -- 모임장 회원은 모임이 있는 동안 지울 수 없음 (탈퇴 처리는 12번 화면 때 정함)
    CONSTRAINT fk_club_leader FOREIGN KEY (leader_id) REFERENCES member (member_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 모임 멤버 (모임 · 회원 한 쌍당 한 줄)
CREATE TABLE IF NOT EXISTS club_member (
    club_member_id BIGINT      NOT NULL AUTO_INCREMENT,
    club_id        BIGINT      NOT NULL,
    member_id      BIGINT      NOT NULL,
    role           VARCHAR(10) NOT NULL,               -- LEADER · MEMBER
    joined_at      DATETIME(6) NOT NULL,
    PRIMARY KEY (club_member_id),
    UNIQUE KEY uk_club_member (club_id, member_id),    -- 가입 중복 금지
    KEY idx_club_member_member (member_id),            -- 내 모임 목록 찾기 빠르게
    -- 모임이 지워지면 멤버 줄도, 회원이 탈퇴하면 그 회원의 멤버 줄도 같이 삭제
    CONSTRAINT fk_club_member_club   FOREIGN KEY (club_id)   REFERENCES club (club_id)     ON DELETE CASCADE,
    CONSTRAINT fk_club_member_member FOREIGN KEY (member_id) REFERENCES member (member_id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 정기 요일 (요일 하나당 한 줄)
CREATE TABLE IF NOT EXISTS club_regular_day (
    club_regular_day_id BIGINT      NOT NULL AUTO_INCREMENT,
    club_id             BIGINT      NOT NULL,
    day_of_week         VARCHAR(10) NOT NULL,          -- MONDAY ~ SUNDAY (java.time.DayOfWeek)
    PRIMARY KEY (club_regular_day_id),
    UNIQUE KEY uk_club_regular_day (club_id, day_of_week),  -- 같은 요일 두 번 금지
    CONSTRAINT fk_club_regular_day_club FOREIGN KEY (club_id) REFERENCES club (club_id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 확인
SHOW TABLES;
