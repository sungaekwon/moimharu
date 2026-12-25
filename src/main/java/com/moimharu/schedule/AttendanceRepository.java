package com.moimharu.schedule;

import java.util.List;

import com.moimharu.schedule.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

// [추가]2026.12.25권성애 — attendance 읽기 · 쓰기
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // 내가 이 일정에 참석했는지 (참석하기 / 참석 완료 결정)
    boolean existsByClubScheduleIdAndMemberId(Long clubScheduleId, Long memberId);

    // 참석 취소 — 지운 줄 수를 돌려줌 (0 이면 참석한 적 없음)
    long deleteByClubScheduleIdAndMemberId(Long clubScheduleId, Long memberId);

    // 07 — 일정 여러 개의 참석을 한 번에 (일정마다 따로 세면 일정 수만큼 SELECT 가 나감)
    List<Attendance> findAllByClubScheduleIdIn(List<Long> clubScheduleIds);
}
