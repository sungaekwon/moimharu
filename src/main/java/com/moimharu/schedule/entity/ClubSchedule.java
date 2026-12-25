package com.moimharu.schedule.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// [추가]2026.12.25권성애 — club_schedule 테이블 (만나는 날 하나당 한 줄)
@Entity
@Table(name = "club_schedule")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClubSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "club_schedule_id")
    private Long clubScheduleId;

    @Column(name = "club_id", nullable = false)
    private Long clubId;

    // 만나는 날 (2026-12-28)
    @Column(name = "schedule_date", nullable = false)
    private LocalDate scheduleDate;

    // 시작 시간 (07:00) — 화면에서 오전 7:00 으로 보여 줌
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "place", nullable = false, length = 50)
    private String place;

    // 빈칸 가능
    @Column(name = "memo", length = 100)
    private String memo;

    // 만든 사람 (회원 번호)
    @Column(name = "created_by", nullable = false)
    private Long createdBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 일정 만들기 (08)
    public static ClubSchedule create(Long clubId, LocalDate scheduleDate, LocalTime startTime,
                                      String place, String memo, Long createdBy) {
        ClubSchedule schedule = new ClubSchedule();
        schedule.clubId = clubId;
        schedule.scheduleDate = scheduleDate;
        schedule.startTime = startTime;
        schedule.place = place;
        schedule.memo = memo;
        schedule.createdBy = createdBy;
        schedule.createdAt = LocalDateTime.now();
        return schedule;
    }

    // 만나는 날짜 + 시간 (지난 일정인지 비교할 때)
    public LocalDateTime getStartDateTime() {
        return LocalDateTime.of(scheduleDate, startTime);
    }
}
