-- =====================================================================
-- 09_daily_task_deleted.sql : 할 일 소프트 삭제 (되돌리기)
-- [추가]2026.12.26권성애
--   deleted_at 이 비어 있으면 = 보이는 할 일 / 시각이 있으면 = 지운 할 일 (화면 · 조회에서 빠짐)
--   지운 지 30일이 지나면 진짜 삭제 (14번 스케줄러 때 붙임)
--
-- ★ 08 다음에 한 번만 실행 (두 번 실행하면 "이미 있는 칸" 오류)
--   [서버]  docker exec -i bustour-mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < ~/moimharu/09_daily_task_deleted.sql
--   [내 PC] docker exec -i moimharu-mysql-local sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < db/09_daily_task_deleted.sql
-- =====================================================================

USE moimharu;

ALTER TABLE daily_task ADD COLUMN deleted_at DATETIME(6) NULL AFTER done_at;

DESC daily_task;
