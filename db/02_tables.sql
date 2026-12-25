-- =====================================================================
-- 02_tables.sql : 서버(bustour-mysql)의 moimharu DB 에 테이블 만들기
-- [추가]2026.12.16권성애
--
-- ★ 서버는 JPA 가 테이블을 만들지 않음 (application-prod.yml 의 ddl-auto: validate)
--   → 이 SQL 을 서버에서 직접 한 번 실행
--   docker exec -i bustour-mysql mysql -u moimharu -p moimharu < db/02_tables.sql
-- ★ 내 PC 는 ddl-auto: update 라 자동으로 만들어짐 (이 파일 필요 없음)
--
-- 지금은 웹 푸시 테스트용 push_subscription 하나만. 기능을 만들 때마다 여기에 추가
-- =====================================================================

USE moimharu;

CREATE TABLE IF NOT EXISTS push_subscription (
    push_subscription_id BIGINT       NOT NULL AUTO_INCREMENT,
    -- [추가]2026.12.25권성애 처음 만들 때는 빈칸 허용 그대로 → db/03_push_subscription_member.sql 이 NOT NULL + FK 로 바꿈
    member_id            BIGINT       NULL,
    endpoint             VARCHAR(500) NOT NULL,
    p256dh               VARCHAR(255) NOT NULL,
    auth                 VARCHAR(255) NOT NULL,
    device_info          VARCHAR(255) NULL,
    created_at           DATETIME(6)  NOT NULL,
    PRIMARY KEY (push_subscription_id),
    UNIQUE KEY uk_push_subscription_endpoint (endpoint)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- [추가]2026.12.24권성애 회원 (카카오 로그인) — Member 엔티티와 같은 모양 (ddl-auto: validate 가 비교함)
CREATE TABLE IF NOT EXISTS member (
    member_id         BIGINT      NOT NULL AUTO_INCREMENT,
    kakao_id          BIGINT      NOT NULL,
    nickname          VARCHAR(50) NOT NULL,
    club_alarm_on     BIT(1)      NOT NULL,
    review_alarm_on   BIT(1)      NOT NULL,
    review_alarm_time TIME        NOT NULL,
    created_at        DATETIME(6) NOT NULL,
    PRIMARY KEY (member_id),
    UNIQUE KEY uk_member_kakao_id (kakao_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- [추가]2026.12.25권성애 로그인 세션 저장 (spring-session-jdbc) — 앱을 다시 켜도 로그인 유지
--   Spring Session 공식 MySQL 스키마와 같은 모양, 다시 실행해도 되게 IF NOT EXISTS + 인덱스를 표 안에
--   ★ 표 이름은 Spring Session 이 정한 이름이라 바꾸지 않음 (대문자 그대로)
CREATE TABLE IF NOT EXISTS SPRING_SESSION (
    PRIMARY_ID            CHAR(36)     NOT NULL,
    SESSION_ID            CHAR(36)     NOT NULL,
    CREATION_TIME         BIGINT       NOT NULL,
    LAST_ACCESS_TIME      BIGINT       NOT NULL,
    MAX_INACTIVE_INTERVAL INT          NOT NULL,
    EXPIRY_TIME           BIGINT       NOT NULL,
    PRINCIPAL_NAME        VARCHAR(100) NULL,
    CONSTRAINT SPRING_SESSION_PK PRIMARY KEY (PRIMARY_ID),
    UNIQUE KEY SPRING_SESSION_IX1 (SESSION_ID),
    KEY SPRING_SESSION_IX2 (EXPIRY_TIME),
    KEY SPRING_SESSION_IX3 (PRINCIPAL_NAME)
) ENGINE = InnoDB ROW_FORMAT = DYNAMIC;

CREATE TABLE IF NOT EXISTS SPRING_SESSION_ATTRIBUTES (
    SESSION_PRIMARY_ID CHAR(36)     NOT NULL,
    ATTRIBUTE_NAME     VARCHAR(200) NOT NULL,
    ATTRIBUTE_BYTES    BLOB         NOT NULL,
    CONSTRAINT SPRING_SESSION_ATTRIBUTES_PK PRIMARY KEY (SESSION_PRIMARY_ID, ATTRIBUTE_NAME),
    CONSTRAINT SPRING_SESSION_ATTRIBUTES_FK FOREIGN KEY (SESSION_PRIMARY_ID) REFERENCES SPRING_SESSION (PRIMARY_ID) ON DELETE CASCADE
) ENGINE = InnoDB ROW_FORMAT = DYNAMIC;
