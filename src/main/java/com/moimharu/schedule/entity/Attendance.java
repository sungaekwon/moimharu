package com.moimharu.schedule.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// [추가]2026.12.25권성애 — attendance 테이블 (일정 · 회원 한 쌍당 한 줄)
@Entity
@Table(name = "attendance",
        // 같은 일정에 같은 회원이 두 번 참석할 수 없음
        uniqueConstraints = @UniqueConstraint(name = "uk_attendance", columnNames = {"club_schedule_id", "member_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "attendance_id")
    private Long attendanceId;

    @Column(name = "club_schedule_id", nullable = false)
    private Long clubScheduleId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    // 참석 누른 시각 (참석자 이름을 누른 순서대로 보여 줄 때)
    @Column(name = "attended_at", nullable = false)
    private LocalDateTime attendedAt;

    // 참석하기
    public static Attendance create(Long clubScheduleId, Long memberId) {
        Attendance attendance = new Attendance();
        attendance.clubScheduleId = clubScheduleId;
        attendance.memberId = memberId;
        attendance.attendedAt = LocalDateTime.now();
        return attendance;
    }
}
