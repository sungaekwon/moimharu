package com.moimharu.schedule;

import java.time.LocalDate;
import java.util.List;

import com.moimharu.schedule.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// [추가]2026.12.25권성애 — attendance 읽기 · 쓰기
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // 내가 이 일정에 참석했는지 (참석하기 / 참석 완료 결정)
    boolean existsByClubScheduleIdAndMemberId(Long clubScheduleId, Long memberId);

    // 참석 취소 — 지운 줄 수를 돌려줌 (0 이면 참석한 적 없음)
    long deleteByClubScheduleIdAndMemberId(Long clubScheduleId, Long memberId);

    // 07 — 일정 여러 개의 참석을 한 번에 (일정마다 따로 세면 일정 수만큼 SELECT 가 나감)
    List<Attendance> findAllByClubScheduleIdIn(List<Long> clubScheduleIds);

    // [추가]2026.12.28권성애 19번 모임 나가기 — 이 모임의 "오늘 이후" 일정에 한 내 참석만 지움 (지난 참석 기록은 남김)
    //   조건부 DELETE 한 번 (일정마다 따로 지우지 않음) → 지운 줄 수를 돌려줌
    //   @Param 이름 직접 (VS Code 실행은 -parameters 없이 컴파일)
    @Modifying
    @Query("DELETE FROM Attendance a WHERE a.memberId = :memberId AND a.clubScheduleId IN "
            + "(SELECT s.clubScheduleId FROM ClubSchedule s WHERE s.clubId = :clubId AND s.scheduleDate >= :today)")
    int deleteFutureByClubIdAndMemberId(@Param("clubId") Long clubId, @Param("memberId") Long memberId,
                                        @Param("today") LocalDate today);
}
