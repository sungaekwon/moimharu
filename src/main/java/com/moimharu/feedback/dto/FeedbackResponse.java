package com.moimharu.feedback.dto;

import java.time.LocalDateTime;

import com.moimharu.feedback.entity.Feedback;
import com.moimharu.feedback.entity.FeedbackCategory;
import com.moimharu.feedback.entity.FeedbackScreen;
import com.moimharu.feedback.entity.FeedbackStatus;

// [추가]2026.12.29권성애 20번 — 의견 한 건 (내가 보낸 의견 · 운영 탭 목록 공통)
//   hasImage : 사진이 있으면 true → 화면이 GET /api/feedback/{id}/image 로 불러옴 (파일 이름은 안 보냄)
//   nickname : 운영 탭에서만 채움 (내가 보낸 의견에서는 null)
public record FeedbackResponse(
        Long feedbackId,
        FeedbackCategory category,
        FeedbackScreen screen,
        String content,
        boolean hasImage,
        FeedbackStatus status,
        String adminReply,
        LocalDateTime createdAt,
        String nickname) {

    public static FeedbackResponse of(Feedback feedback, String nickname) {
        return new FeedbackResponse(feedback.getFeedbackId(), feedback.getCategory(), feedback.getScreen(),
                feedback.getContent(), feedback.getImageName() != null, feedback.getStatus(),
                feedback.getAdminReply(), feedback.getCreatedAt(), nickname);
    }
}
