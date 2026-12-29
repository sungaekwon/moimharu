-- =====================================================================
-- 13_feedback.sql : 20번 의견 보내기 · 운영자
-- [추가]2026.12.29권성애
--   ① member.role : USER(일반) / ADMIN(운영자) — 기존 회원은 모두 USER
--   ② feedback    : 의견 하나 = 한 줄 (사진은 서버 디스크, 여기에는 파일 이름만)
--   ★ 서버는 ddl-auto validate → 이 SQL 을 먼저 실행한 뒤 push
--   ★ 운영자 지정은 맨 아래 UPDATE (회원 번호 확인 뒤 주석을 풀어서 한 번만)
-- =====================================================================
USE moimharu;

ALTER TABLE member
    ADD COLUMN role VARCHAR(10) NOT NULL DEFAULT 'USER' AFTER nickname;

CREATE TABLE feedback (
    feedback_id  BIGINT       NOT NULL AUTO_INCREMENT,
    member_id    BIGINT       NOT NULL,
    category     VARCHAR(15)  NOT NULL COMMENT 'ERROR 오류 / INCONVENIENCE 불편 / SUGGESTION 제안',
    screen       VARCHAR(10)  NOT NULL COMMENT 'HOME · CLUB · RECORD · ME · LOGIN · ALARM · ETC',
    content      VARCHAR(500) NOT NULL,
    image_name   VARCHAR(100) NULL     COMMENT '서버 /app/uploads 안의 무작위 파일 이름 (없으면 NULL)',
    status       VARCHAR(10)  NOT NULL DEFAULT 'RECEIVED' COMMENT 'RECEIVED 접수 / CHECKED 확인 / DONE 반영 / REJECTED 안 함',
    admin_reply  VARCHAR(500) NULL,
    created_at   DATETIME(6)  NOT NULL,
    updated_at   DATETIME(6)  NOT NULL,
    PRIMARY KEY (feedback_id),
    CONSTRAINT fk_feedback_member FOREIGN KEY (member_id) REFERENCES member (member_id),
    -- 내가 보낸 의견 (최신순)
    INDEX idx_feedback_member (member_id, created_at),
    -- 운영 탭 상태별 목록 (최신순)
    INDEX idx_feedback_status (status, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

DESC member;
DESC feedback;

-- 운영자 지정 (내 회원 번호를 SELECT member_id, nickname FROM member; 로 확인한 뒤)
-- UPDATE member SET role = 'ADMIN' WHERE member_id = 2;
