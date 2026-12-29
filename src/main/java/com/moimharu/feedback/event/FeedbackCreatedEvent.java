package com.moimharu.feedback.event;

import com.moimharu.feedback.entity.FeedbackCategory;

// [추가]2026.12.29권성애 20번 — "새 의견이 왔다" 이벤트 (FeedbackService.create 가 던짐)
//   받는 곳: NotificationEventListener.onFeedbackCreated → 커밋 뒤 운영자(ADMIN)에게 알림
//   알림 글에 쓸 앞부분(최대 30자)을 담아 둠
public record FeedbackCreatedEvent(Long feedbackId, FeedbackCategory category, String contentHead) {
}
