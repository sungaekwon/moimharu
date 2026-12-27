package com.moimharu.schedule;

import java.time.LocalDate;
import java.util.List;

import com.moimharu.schedule.entity.ClubSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// [추가]2026.12.25권성애 — club_schedule 읽기 · 쓰기
public interface ClubScheduleRepository extends JpaRepository<ClubSchedule, Long> {

    // 07 — 오늘 이후 일정을 날짜 → 시간 순으로 (오늘 일정은 시간이 지나도 오늘 안에는 보임)
    @Query("""
            SELECT s FROM ClubSchedule s
            WHERE s.clubId = :clubId AND s.scheduleDate >= :today
            ORDER BY s.scheduleDate, s.startTime
            """)
    // @Param 이름을 직접 적음 — VS Code 실행은 -parameters 없이 컴파일돼서 변수 이름을 못 읽음
    List<ClubSchedule> findUpcomingByClubId(@Param("clubId") Long clubId, @Param("today") LocalDate today);

    // [추가]2026.12.26권성애 03 홈 — 내가 멤버인 모임들의 내일 일정 (시간 순)
    @Query("""
            SELECT s FROM ClubSchedule s
            WHERE s.scheduleDate = :tomorrow
              AND s.clubId IN (SELECT cm.clubId FROM ClubMember cm WHERE cm.memberId = :memberId)
            ORDER BY s.startTime
            """)
    List<ClubSchedule> findTomorrowByMemberId(@Param("memberId") Long memberId, @Param("tomorrow") LocalDate tomorrow);

    // [추가]2026.12.27권성애 13번 기록 — 기간 안에서 내가 참석한 일정 (날짜 → 시간 순)
    //   attendance 에는 날짜가 없어서 일정(club_schedule)의 날짜로 거름
    @Query("""
            SELECT s FROM ClubSchedule s
            WHERE s.scheduleDate BETWEEN :start AND :end
              AND s.clubScheduleId IN (SELECT a.clubScheduleId FROM Attendance a WHERE a.memberId = :memberId)
            ORDER BY s.scheduleDate, s.startTime
            """)
    List<ClubSchedule> findAttendedByMemberId(@Param("memberId") Long memberId,
                                              @Param("start") LocalDate start, @Param("end") LocalDate end);
}
