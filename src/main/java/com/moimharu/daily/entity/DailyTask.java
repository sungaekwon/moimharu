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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.type.SqlTypes;

// [추가]2026.12.26권성애 — daily_task 테이블 (할 일 하나당 한 줄)
@Entity
@Table(name = "daily_task")
// [추가]2026.12.26권성애 소프트 삭제 — JPA 로 읽을 때마다 WHERE 에 이 조건이 자동으로 붙음 (지운 할 일은 안 보임)
//   네이티브 쿼리(@Query nativeQuery = true)에는 안 붙음 → 되돌리기의 findDeletedById 가 지운 것을 찾을 수 있는 이유
@SQLRestriction("deleted_at IS NULL")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DailyTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "daily_task_id")
    private Long dailyTaskId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    @Column(name = "task_date", nullable = false)
    private LocalDate taskDate;

    @Column(name = "title", nullable = false, length = 50)
    private String title;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "time_slot", nullable = false, length = 10)
    private TimeSlot timeSlot;

    // 연결한 모임 (빈칸 가능, 모임이 지워지면 DB 가 빈칸으로 바꿈)
    @Column(name = "club_id")
    private Long clubId;

    @Column(name = "done", nullable = false)
    private boolean done;

    @Column(name = "done_at")
    private LocalDateTime doneAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // [추가]2026.12.26권성애 지운 시각 (비어 있으면 보이는 할 일)
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // 할 일 추가 (09)
    public static DailyTask create(Long memberId, LocalDate taskDate, String title, TimeSlot timeSlot, Long clubId) {
        DailyTask task = new DailyTask();
        task.memberId = memberId;
        task.taskDate = taskDate;
        task.title = title;
        task.timeSlot = timeSlot;
        task.clubId = clubId;
        task.done = false;
        task.createdAt = LocalDateTime.now();
        return task;
    }

    // 체크 · 체크 해제 (체크하면 시각 저장, 해제하면 지움)
    public void changeDone(boolean done) {
        this.done = done;
        this.doneAt = done ? LocalDateTime.now() : null;
    }

    // [추가]2026.12.26권성애 소프트 삭제 — 줄은 남기고 지운 시각만 적음
    public void markDeleted() {
        this.deletedAt = LocalDateTime.now();
    }

    // [추가]2026.12.26권성애 되돌리기 — 지운 시각을 비움
    public void restore() {
        this.deletedAt = null;
    }
}
