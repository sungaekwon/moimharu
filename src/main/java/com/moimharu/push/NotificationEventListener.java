package com.moimharu.push;

import com.moimharu.club.event.ClubLeftEvent;
import com.moimharu.feedback.event.FeedbackCreatedEvent;
import com.moimharu.schedule.event.AttendanceCreatedEvent;
import com.moimharu.schedule.event.ScheduleCanceledEvent;
import com.moimharu.schedule.event.ScheduleCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// [추가]2026.12.26권성애 — 일정 · 참석 이벤트를 받아 알림을 보내는 입구
//   ★ 우리 코드가 직접 부르지 않음. 스프링이 publishEvent(이벤트) 의 "타입"을 보고 아래 메서드를 찾아 부름
//   AFTER_COMMIT : 저장(커밋)이 성공한 뒤에만 (롤백되면 안 부름)
//   @Async       : 요청 스레드가 아니라 알림 스레드(notification-1, 2)에서 → 사용자는 기다리지 않음
//   알림 스레드에서 오류가 나도 사용자 응답에는 영향 없음 → 로그만 남김
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationService notificationService;

    // ScheduleCreatedEvent 타입 → 새 일정 알림
    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onScheduleCreated(ScheduleCreatedEvent event) {
        try {
            notificationService.notifyNewSchedule(event);
        } catch (Exception e) {
            log.warn("새 일정 알림 실패 scheduleId={}", event.scheduleId(), e);
        }
    }

    // AttendanceCreatedEvent 타입 → 참석 알림
    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onAttendanceCreated(AttendanceCreatedEvent event) {
        try {
            notificationService.notifyAttendance(event);
        } catch (Exception e) {
            log.warn("참석 알림 실패 scheduleId={} attendeeId={}", event.scheduleId(), event.attendeeId(), e);
        }
    }

    // ScheduleCanceledEvent 타입 → 일정 취소 알림
    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onScheduleCanceled(ScheduleCanceledEvent event) {
        try {
            notificationService.notifyScheduleCancel(event);
        } catch (Exception e) {
            log.warn("일정 취소 알림 실패 scheduleId={}", event.scheduleId(), e);
        }
    }

    // [추가]2026.12.28권성애 19번 ClubLeftEvent 타입 → 모임 나감 알림 (모임장에게)
    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onClubLeft(ClubLeftEvent event) {
        try {
            notificationService.notifyClubLeave(event);
        } catch (Exception e) {
            log.warn("모임 나감 알림 실패 clubId={} leaverId={}", event.clubId(), event.leaverId(), e);
        }
    }

    // [추가]2026.12.29권성애 20번 FeedbackCreatedEvent 타입 → 새 의견 알림 (운영자에게)
    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onFeedbackCreated(FeedbackCreatedEvent event) {
        try {
            notificationService.notifyFeedback(event);
        } catch (Exception e) {
            log.warn("새 의견 알림 실패 feedbackId={}", event.feedbackId(), e);
        }
    }
}
