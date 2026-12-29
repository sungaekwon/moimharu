package com.moimharu.feedback.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.moimharu.feedback.entity.FeedbackStatus;

// [추가]2026.12.29권성애 20-② 운영자 저장 — PATCH /api/admin/feedback/{feedbackId}
//   예) {"status":"DONE","adminReply":"1.05 업데이트에서 넣었어요"}
//   adminReply 는 비워도 됨 (빈 글자면 답 없음으로 저장)
public record FeedbackUpdateRequest(
        @NotNull FeedbackStatus status,
        @Size(max = 500) String adminReply) {
}
