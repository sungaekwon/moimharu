-- =====================================================================
-- 08_daily_task.sql : 12번 하루 할 일 (기획 단계 2-5)
-- [추가]2026.12.26권성애
--
-- ★ 07 다음에 실행 (IF NOT EXISTS 라 다시 실행해도 됨)
--   [서버]  docker exec -i bustour-mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < ~/moimharu/08_daily_task.sql
--   [내 PC] docker exec -i moimharu-mysql-local sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < db/08_daily_task.sql
-- =====================================================================

USE moimharu;

-- 하루 할 일 (할 일 하나당 한 줄)
CREATE TABLE IF NOT EXISTS daily_task (
    daily_task_id BIGINT      NOT NULL AUTO_INCREMENT,
    member_id     BIGINT      NOT NULL,                 -- 내 할 일
    task_date     DATE        NOT NULL,                 -- 2026-12-26
    title         VARCHAR(50) NOT NULL,                 -- 운동하기
    time_slot     VARCHAR(10) NOT NULL,                 -- MORNING · LUNCH · EVENING · ALLDAY
    club_id       BIGINT      NULL,                     -- 연결한 모임 (선택, 하나만)
    done          BIT(1)      NOT NULL DEFAULT b'0',    -- 완료 여부
    done_at       DATETIME(6) NULL,                     -- 체크한 시각
    created_at    DATETIME(6) NOT NULL,
    PRIMARY KEY (daily_task_id),
    -- 그날 내 할 일 · 한 주 내 할 일을 빨리 찾기
    KEY idx_daily_task_member_date (member_id, task_date),
    -- 회원이 탈퇴하면 그 회원의 할 일도 삭제
    CONSTRAINT fk_daily_task_member FOREIGN KEY (member_id) REFERENCES member (member_id) ON DELETE CASCADE,
    -- 모임이 지워지면 할 일은 남기고 연결만 빈칸 (내가 한 일 기록은 그대로)
    CONSTRAINT fk_daily_task_club   FOREIGN KEY (club_id)   REFERENCES club (club_id)     ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

SHOW TABLES;
