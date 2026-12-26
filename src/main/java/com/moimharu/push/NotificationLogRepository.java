package com.moimharu.push;

import com.moimharu.push.entity.NotificationLog;
import com.moimharu.push.entity.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

// [추가]2026.12.26권성애 — notification_log 읽기 · 쓰기
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {

    // 이 사람에게 이 알림을 이미 보냈는지 (먼저 확인 → 최종 방어는 유니크 uk_notification_log)
    boolean existsByMemberIdAndNotificationTypeAndTargetKey(Long memberId, NotificationType notificationType, String targetKey);
}
