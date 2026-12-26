package com.moimharu.schedule;

import java.time.LocalDateTime;
import java.time.ZoneId;

import com.moimharu.club.ClubMemberRepository;
import com.moimharu.schedule.entity.Attendance;
import com.moimharu.schedule.entity.ClubSchedule;
import com.moimharu.schedule.event.AttendanceCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// [추가]2026.12.25권성애 — 참석 업무 (12/15 설계: attend · cancelAttendance)
//   참석 알림(notifyAttendance)은 11번 알림 때 attend 끝에 붙임
@Service
@RequiredArgsConstructor
public class AttendanceService {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final AttendanceRepository attendanceRepository;
    private final ClubScheduleRepository clubScheduleRepository;
    private final ClubMemberRepository clubMemberRepository;
    // [추가]2026.12.26권성애 이벤트 전달 도구 (스프링 기본)
    private final ApplicationEventPublisher eventPublisher;

    // 참석하기: 일정(404) → 멤버(403) → 지난 일정(400) → 이미 참석(409) → 저장
    @Transactional
    public void attend(Long memberId, Long scheduleId) {
        ClubSchedule schedule = findScheduleForMember(memberId, scheduleId);
        if (schedule.getStartDateTime().isBefore(LocalDateTime.now(SEOUL))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "지난 일정에는 참석할 수 없어요");
        }
        if (attendanceRepository.existsByClubScheduleIdAndMemberId(scheduleId, memberId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 참석했어요");
        }
        try {
            // saveAndFlush: 두 번 빠르게 눌러 유니크(uk_attendance)에 걸리면 여기서 잡힘
            attendanceRepository.saveAndFlush(Attendance.create(scheduleId, memberId));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 참석했어요");
        }
        // [추가]2026.12.26권성애 커밋 뒤 다른 멤버에게 참석 알림 (같은 사람 · 같은 일정은 한 번만 — notification_log)
        eventPublisher.publishEvent(new AttendanceCreatedEvent(scheduleId, memberId));
    }

    // 참석 취소: 일정(404) → 멤버(403) → 지난 일정은 취소 불가(400) → 내 참석 줄 삭제 (기록이 없어도 성공)
    @Transactional
    public void cancelAttendance(Long memberId, Long scheduleId) {
        ClubSchedule schedule = findScheduleForMember(memberId, scheduleId);
        if (schedule.getStartDateTime().isBefore(LocalDateTime.now(SEOUL))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "지난 일정은 참석을 취소할 수 없어요");
        }
        // [추가]2026.12.25권성애 참석 기록이 없어도 오류로 보지 않음 (이미 취소된 상태 = 원하는 결과 → 204)
        //   → 404 는 "일정이 없음(지워짐)" 한 가지 뜻만 남김
        attendanceRepository.deleteByClubScheduleIdAndMemberId(scheduleId, memberId);
    }

    // 일정 있는지(404) → 그 모임 멤버인지(403)
    private ClubSchedule findScheduleForMember(Long memberId, Long scheduleId) {
        ClubSchedule schedule = clubScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "일정이 없어요"));
        if (!clubMemberRepository.existsByClubIdAndMemberId(schedule.getClubId(), memberId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "모임 멤버만 참석할 수 있어요");
        }
        return schedule;
    }
}
