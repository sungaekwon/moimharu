package com.moimharu.club.entity;

import java.time.DayOfWeek;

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

// [추가]2026.12.25권성애 — club_regular_day 테이블 (정기 요일 하나당 한 줄)
//   예) 월 · 수 · 금 모임 → MONDAY, WEDNESDAY, FRIDAY 세 줄
//   요일은 자바 기본 java.time.DayOfWeek (새 enum 을 만들지 않음)
@Entity
@Table(name = "club_regular_day",
        // 같은 모임에 같은 요일 두 번 금지
        uniqueConstraints = @UniqueConstraint(name = "uk_club_regular_day", columnNames = {"club_id", "day_of_week"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClubRegularDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "club_regular_day_id")
    private Long clubRegularDayId;

    @Column(name = "club_id", nullable = false)
    private Long clubId;

    // MONDAY ~ SUNDAY
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "day_of_week", nullable = false, length = 10)
    private DayOfWeek dayOfWeek;

    public static ClubRegularDay create(Long clubId, DayOfWeek dayOfWeek) {
        ClubRegularDay regularDay = new ClubRegularDay();
        regularDay.clubId = clubId;
        regularDay.dayOfWeek = dayOfWeek;
        return regularDay;
    }
}
