-- =====================================================================
-- 07_notification_log.sql : 11번 알림 (참석 · 새 일정 · 일정 취소)
-- [추가]2026.12.26권성애
--   ① notification_log 표 만들기 (같은 알림 두 번 금지 + 보낸 결과 기록)
--   ② member : club_alarm_on 한 칸 → 알림 종류별 3칸 (지금 값을 그대로 옮긴 뒤 옛 칸 삭제)
--   ③ club_member : alarm_on 칸 추가 (이 모임 알림만 끄기)
--
-- ★ 06 다음에 한 번만 실행 (② ③ 은 두 번 실행하면 "이미 있는 칸" 오류)
--   [서버]  docker exec -i bustour-mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < ~/moimharu/07_notification_log.sql
--   [내 PC] docker exec -i moimharu-mysql-local sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < db/07_notification_log.sql
--   [서버] 는 실행한 뒤 바로 push (그 사이 몇 분은 /api/member/me 가 500 — 옛 앱이 club_alarm_on 을 찾음)
-- =====================================================================

USE moimharu;

-- ① 알림 발송 기록 (받는 사람 한 명 · 알림 한 건당 한 줄)
CREATE TABLE IF NOT EXISTS notification_log (
    notification_log_id BIGINT       NOT NULL AUTO_INCREMENT,
    member_id           BIGINT       NOT NULL,              -- 받는 사람
    notification_type   VARCHAR(20)  NOT NULL,              -- NEW_SCHEDULE · ATTEND · SCHEDULE_CANCEL (14번 DAILY_REVIEW)
    target_key          VARCHAR(50)  NOT NULL,              -- 새 일정 · 취소 = 일정 번호 "12", 참석 = "12:3" (일정:참석자)
    status              VARCHAR(10)  NOT NULL,              -- READY · SENT · FAILED
    sent_at             DATETIME(6)  NULL,                  -- 보낸 시각
    fail_reason         VARCHAR(100) NULL,                  -- 기기 없음 · 410 구독 만료 등
    created_at          DATETIME(6)  NOT NULL,
    PRIMARY KEY (notification_log_id),
    -- 같은 사람에게 같은 알림은 한 번만 (참석 → 취소 → 다시 참석해도 참석 알림은 한 번)
    UNIQUE KEY uk_notification_log (member_id, notification_type, target_key),
    -- 회원이 탈퇴하면 그 회원의 기록도 삭제
    CONSTRAINT fk_notification_log_member FOREIGN KEY (member_id) REFERENCES member (member_id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ② 회원 알림 칸: 종류별 3칸 추가 → 지금 club_alarm_on 값 옮기기 → 옛 칸 삭제
ALTER TABLE member
    ADD COLUMN new_schedule_alarm_on    BIT(1) NOT NULL DEFAULT b'1' AFTER nickname,
    ADD COLUMN attend_alarm_on          BIT(1) NOT NULL DEFAULT b'1' AFTER new_schedule_alarm_on,
    ADD COLUMN schedule_cancel_alarm_on BIT(1) NOT NULL DEFAULT b'1' AFTER attend_alarm_on;
UPDATE member SET new_schedule_alarm_on = club_alarm_on, attend_alarm_on = club_alarm_on, schedule_cancel_alarm_on = club_alarm_on;
ALTER TABLE member DROP COLUMN club_alarm_on;

-- ③ 이 모임 알림 켜기 · 끄기 (기본 켜짐 — 지금 멤버도 모두 켜짐)
ALTER TABLE club_member ADD COLUMN alarm_on BIT(1) NOT NULL DEFAULT b'1' AFTER role;

-- 확인
DESC member;
DESC club_member;
SHOW TABLES;
