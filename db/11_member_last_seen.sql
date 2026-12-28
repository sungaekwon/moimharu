-- =====================================================================
-- 11_member_last_seen.sql : 17번 "오늘 쓴 사람" 세기용 칸
-- [추가]2026.12.28권성애
--
-- ★ 칸 추가만 → SQL 먼저 실행 → 그다음 push (옛 앱은 모르는 칸이라 영향 없음)
--   [서버]  docker exec -i bustour-mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < ~/moimharu/11_member_last_seen.sql
--   [내 PC] docker exec -i moimharu-mysql-local sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < db/11_member_last_seen.sql
-- =====================================================================

USE moimharu;

-- 마지막으로 앱을 쓴 시각 (하루 첫 요청 때만 갱신, 처음엔 NULL)
ALTER TABLE member ADD COLUMN last_seen_at DATETIME(6) NULL AFTER created_at;

DESC member;
