package com.moimharu.push.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// [추가]2026.12.26권성애 — notification_log 테이블 (받는 사람 한 명 · 알림 한 건당 한 줄)
@Entity
@Table(name = "notification_log",
        // 같은 사람에게 같은 알림은 한 번만
        uniqueConstraints = @UniqueConstraint(name = "uk_notification_log",
                columnNames = {"member_id", "notification_type", "target_key"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_log_id")
    private Long notificationLogId;

    // 받는 사람
    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "notification_type", nullable = false, length = 20)
    private NotificationType notificationType;

    // 새 일정 · 취소 = "12", 참석 = "12:3"
    @Column(name = "target_key", nullable = false, length = 50)
    private String targetKey;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 10)
    private NotificationStatus status;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "fail_reason", length = 100)
    private String failReason;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 보내기 전 기록 (READY)
    public static NotificationLog create(Long memberId, NotificationType notificationType, String targetKey) {
        NotificationLog log = new NotificationLog();
        log.memberId = memberId;
        log.notificationType = notificationType;
        log.targetKey = targetKey;
        log.status = NotificationStatus.READY;
        log.createdAt = LocalDateTime.now();
        return log;
    }

    // 기기 한 대 이상 접수 성공
    public void markSent() {
        this.status = NotificationStatus.SENT;
        this.sentAt = LocalDateTime.now();
    }

    // 모두 실패 (이유는 100자까지)
    public void markFailed(String failReason) {
        this.status = NotificationStatus.FAILED;
        this.failReason = failReason.length() > 100 ? failReason.substring(0, 100) : failReason;
    }
}
