-- =====================================================================
-- 12_club_leave_alarm.sql : 19번 모임 나감 알림 설정 칸
-- [추가]2026.12.28권성애
--   내가 모임장인 모임에서 누가 나가면 알림 받기 (기본 켜짐 → 기존 회원도 모두 켜짐)
--   ★ 서버는 ddl-auto validate → 이 SQL 을 먼저 실행한 뒤 push
--   notification_log.notification_type 은 VARCHAR(20) 이라 CLUB_LEAVE 를 위한 변경 없음
-- =====================================================================
USE moimharu;

ALTER TABLE member
    ADD COLUMN club_leave_alarm_on BOOLEAN NOT NULL DEFAULT TRUE AFTER schedule_cancel_alarm_on;

DESC member;
