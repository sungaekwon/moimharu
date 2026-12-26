package com.moimharu.daily;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.moimharu.daily.entity.DailyTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// [추가]2026.12.26권성애 — daily_task 읽기 · 쓰기
public interface DailyTaskRepository extends JpaRepository<DailyTask, Long> {

    // 03 홈 — 그날 내 할 일
    List<DailyTask> findAllByMemberIdAndTaskDate(Long memberId, LocalDate taskDate);

    // 03 홈 — 한 주 내 할 일 (날짜 칸의 점 표시), 13번 기록에서도 사용
    List<DailyTask> findAllByMemberIdAndTaskDateBetween(Long memberId, LocalDate start, LocalDate end);

    // [추가]2026.12.26권성애 되돌리기 — 지운 할 일만 찾기
    //   JPQL · 이름 규칙 메서드는 @SQLRestriction(deleted_at IS NULL)이 붙어 지운 것을 못 찾음 → 네이티브 SQL 로
    @Query(value = "SELECT * FROM daily_task WHERE daily_task_id = :taskId AND deleted_at IS NOT NULL", nativeQuery = true)
    Optional<DailyTask> findDeletedById(@Param("taskId") Long taskId);
}
