package com.moimharu.daily.entity;

import java.time.LocalDate;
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

// [추가]2026.12.27권성애 — daily_review 테이블 (회원 · 날짜 한 쌍당 한 줄)
@Entity
@Table(name = "daily_review",
        // 하루에 하나만 — 같은 날 다시 쓰면 새 줄이 아니라 고침
        uniqueConstraints = @UniqueConstraint(name = "uk_daily_review", columnNames = {"member_id", "review_date"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DailyReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "daily_review_id")
    private Long dailyReviewId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(name = "review_date", nullable = false)
    private LocalDate reviewDate;

    // 기분 — 숫자가 아니라 이름(GOOD)으로 저장
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "mood", nullable = false, length = 10)
    private Mood mood;

    // 한 줄 메모 (빈칸 가능)
    @Column(name = "memo", length = 200)
    private String memo;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 마지막으로 고친 시각 (처음 쓸 때는 created_at 과 같음)
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 처음 쓰기
    public static DailyReview create(Long memberId, LocalDate reviewDate, Mood mood, String memo) {
        DailyReview review = new DailyReview();
        review.memberId = memberId;
        review.reviewDate = reviewDate;
        review.mood = mood;
        review.memo = memo;
        review.createdAt = LocalDateTime.now();
        review.updatedAt = review.createdAt;
        return review;
    }

    // 고치기 (기분 · 메모를 바꾸고 고친 시각 적기)
    public void change(Mood mood, String memo) {
        this.mood = mood;
        this.memo = memo;
        this.updatedAt = LocalDateTime.now();
    }
}
