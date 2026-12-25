-- =====================================================================
-- 06_schedule.sql : 일정 · 참석 테이블 2개 (남은 일 10번 2-4 일정 · 참석)
-- [추가]2026.12.25권성애
--
-- ★ 04 다음에 실행 (club 표가 먼저 있어야 외래키를 걸 수 있음). IF NOT EXISTS 라 다시 실행해도 됨
--   [서버] docker exec -i bustour-mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < ~/moimharu/06_schedule.sql
--   [내 PC] docker exec -i moimharu-mysql-local sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < db/06_schedule.sql
--          (내 PC 도 스프링부트를 켜기 전에 실행 → JPA 가 만드는 대신 서버와 똑같은 외래키 · 이름으로)
-- =====================================================================

USE moimharu;

-- 모임 일정 (만나는 날 하나당 한 줄)
CREATE TABLE IF NOT EXISTS club_schedule (
    club_schedule_id BIGINT       NOT NULL AUTO_INCREMENT,
    club_id          BIGINT       NOT NULL,
    schedule_date    DATE         NOT NULL,              -- 2026-12-28
    start_time       TIME         NOT NULL,              -- 07:00:00 (화면은 오전 7:00)
    place            VARCHAR(50)  NOT NULL,              -- 정문 앞
    memo             VARCHAR(100) NULL,                  -- 비 오면 취소해요
    created_by       BIGINT       NOT NULL,              -- 만든 사람 (member.member_id)
    created_at       DATETIME(6)  NOT NULL,
    PRIMARY KEY (club_schedule_id),
    -- 모임의 다가오는 일정을 날짜순으로 찾기 빠르게
    KEY idx_club_schedule_club_date (club_id, schedule_date),
    -- 모임이 지워지면 일정도 같이 삭제
    CONSTRAINT fk_club_schedule_club   FOREIGN KEY (club_id)    REFERENCES club (club_id)     ON DELETE CASCADE,
    -- 만든 회원이 탈퇴하면 그 회원이 만든 일정도 삭제 (탈퇴 처리는 12번 화면 때 다시 정함)
    CONSTRAINT fk_club_schedule_member FOREIGN KEY (created_by) REFERENCES member (member_id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- 참석 (일정 · 회원 한 쌍당 한 줄)
CREATE TABLE IF NOT EXISTS attendance (
    attendance_id    BIGINT      NOT NULL AUTO_INCREMENT,
    club_schedule_id BIGINT      NOT NULL,
    member_id        BIGINT      NOT NULL,
    attended_at      DATETIME(6) NOT NULL,               -- 참석 누른 시각
    PRIMARY KEY (attendance_id),
    UNIQUE KEY uk_attendance (club_schedule_id, member_id),  -- 참석 중복 금지
    KEY idx_attendance_member (member_id),
    -- 일정이 지워지면 참석 줄도, 회원이 탈퇴하면 그 회원의 참석 줄도 같이 삭제
    CONSTRAINT fk_attendance_schedule FOREIGN KEY (club_schedule_id) REFERENCES club_schedule (club_schedule_id) ON DELETE CASCADE,
    CONSTRAINT fk_attendance_member   FOREIGN KEY (member_id)        REFERENCES member (member_id)               ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

SHOW TABLES;
