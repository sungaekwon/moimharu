-- =====================================================================
-- 03_push_subscription_member.sql : push_subscription.member_id 임시 빈칸 허용 끝 (남은 일 7번 3-2)
-- [추가]2026.12.25권성애
--
-- ★ 한 번만 실행 (두 번째는 "외래키가 이미 있음" 오류 — 이미 바뀐 것이라 괜찮음)
-- ★ 02_tables.sql 다음에 실행 (member 표가 먼저 있어야 외래키를 걸 수 있음)
--   서버 : docker exec -i bustour-mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < ~/moimharu/03_push_subscription_member.sql
--   내 PC: docker exec -i moimharu-mysql-local sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < db/03_push_subscription_member.sql
-- =====================================================================

USE moimharu;

-- 1) 회원 번호 없이 저장된 옛 구독(로그인 기능 전 테스트) 삭제
--    → 로그인한 뒤 "알림 허용하기"를 다시 누르면 회원 번호가 들어간 구독으로 다시 저장됨
DELETE FROM push_subscription WHERE member_id IS NULL;

-- 2) 빈칸 허용 → 필수 (NOT NULL)
ALTER TABLE push_subscription MODIFY member_id BIGINT NOT NULL;

-- 3) member 외래키 — 없는 회원 번호는 못 넣음, 회원이 탈퇴(member 삭제)하면 그 회원 구독도 같이 삭제
ALTER TABLE push_subscription
    ADD CONSTRAINT fk_push_subscription_member
    FOREIGN KEY (member_id) REFERENCES member (member_id) ON DELETE CASCADE;

-- 확인
SHOW CREATE TABLE push_subscription;
