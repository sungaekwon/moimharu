-- =====================================================================
-- 10_daily_review.sql : 13번 하루 돌아보기 (기획 단계 2-6)
-- [추가]2026.12.27권성애
--
-- ★ 09 다음에 실행 (IF NOT EXISTS 라 다시 실행해도 됨)
--   [서버]  docker exec -i bustour-mysql sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < ~/moimharu/10_daily_review.sql
--   [내 PC] docker exec -i moimharu-mysql-local sh -c 'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot' < db/10_daily_review.sql
-- =====================================================================

USE moimharu;

-- 하루 돌아보기 (회원 · 날짜 한 쌍당 한 줄 — 다시 쓰면 고침)
CREATE TABLE IF NOT EXISTS daily_review (
    daily_review_id BIGINT       NOT NULL AUTO_INCREMENT,
    member_id       BIGINT       NOT NULL,              -- 내 돌아보기
    review_date     DATE         NOT NULL,              -- 2026-12-27
    mood            VARCHAR(10)  NOT NULL,              -- GREAT · GOOD · SOSO · BAD · TIRED
    memo            VARCHAR(200) NULL,                  -- 한 줄 메모 (선택)
    created_at      DATETIME(6)  NOT NULL,
    updated_at      DATETIME(6)  NOT NULL,              -- 마지막으로 고친 시각
    PRIMARY KEY (daily_review_id),
    -- 하루에 하나만 (같은 날 두 번 저장하면 고침, 동시에 두 번 눌러도 DB 가 막음)
    UNIQUE KEY uk_daily_review (member_id, review_date),
    -- 회원이 탈퇴하면 돌아보기도 삭제
    CONSTRAINT fk_daily_review_member FOREIGN KEY (member_id) REFERENCES member (member_id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

DESC daily_review;
