package com.moimharu.feedback.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// [추가]2026.12.29권성애 20번 — feedback 테이블 (의견 하나 = 한 줄)
//   사진은 서버 디스크(/app/uploads)에 무작위 이름으로, 여기에는 그 이름만 (없으면 null)
//   상태 · 운영자 답은 20-② 운영 탭에서 바꿈
@Entity
@Table(name = "feedback")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "feedback_id")
    private Long feedbackId;

    // 보낸 회원
    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "category", nullable = false, length = 15)
    private FeedbackCategory category;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "screen", nullable = false, length = 10)
    private FeedbackScreen screen;

    @Column(name = "content", nullable = false, length = 500)
    private String content;

    // 사진 파일 이름 (예: 3f2a…9c.png) — 없으면 null
    @Column(name = "image_name", length = 100)
    private String imageName;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 10)
    private FeedbackStatus status;

    // 운영자 답 (20-②) — 사용자의 "내가 보낸 의견"에 보임
    @Column(name = "admin_reply", length = 500)
    private String adminReply;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public static Feedback create(Long memberId, FeedbackCategory category, FeedbackScreen screen, String content, String imageName) {
        Feedback feedback = new Feedback();
        feedback.memberId = memberId;
        feedback.category = category;
        feedback.screen = screen;
        feedback.content = content;
        feedback.imageName = imageName;
        feedback.status = FeedbackStatus.RECEIVED;
        feedback.createdAt = LocalDateTime.now();
        feedback.updatedAt = feedback.createdAt;
        return feedback;
    }

    // [추가]2026.12.29권성애 20-② 운영자가 상태 · 답을 바꿈 (답이 빈 글자면 답 없음)
    public void changeStatus(FeedbackStatus status, String adminReply) {
        this.status = status;
        this.adminReply = adminReply == null || adminReply.isBlank() ? null : adminReply.trim();
        this.updatedAt = LocalDateTime.now();
    }
}
