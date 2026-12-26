package com.moimharu.schedule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.moimharu.club.ClubMemberRepository;
import com.moimharu.club.ClubRepository;
import com.moimharu.club.entity.Club;
import com.moimharu.member.MemberRepository;
import com.moimharu.member.entity.Member;
import com.moimharu.schedule.dto.ScheduleCreateRequest;
import com.moimharu.schedule.dto.ScheduleItemResponse;
import com.moimharu.schedule.entity.Attendance;
import com.moimharu.schedule.entity.ClubSchedule;
import com.moimharu.schedule.event.ScheduleCanceledEvent;
import com.moimharu.schedule.event.ScheduleCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// [추가]2026.12.25권성애 — 일정 업무 (12/15 설계: createSchedule · getUpcomingSchedule + 삭제)
//   새 일정 알림(notifyNewSchedule)은 11번 알림 때 createSchedule 끝에 붙임
@Service
@RequiredArgsConstructor
public class ClubScheduleService {

    // 서버 시간대와 상관없이 한국 날짜 · 시간으로 "오늘", "지났는지"를 정함
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final ClubScheduleRepository clubScheduleRepository;
    private final AttendanceRepository attendanceRepository;
    private final ClubRepository clubRepository;
    private final ClubMemberRepository clubMemberRepository;
    private final MemberRepository memberRepository;
    // [추가]2026.12.26권성애 스프링이 처음부터 가진 이벤트 전달 도구 (만들 필요 없이 주입만)
    private final ApplicationEventPublisher eventPublisher;

    // 08 — 일정 만들기: 모임 있는지(404) → 멤버인지(403) → 지난 시간인지(400) → 저장
    // @return 새 일정 번호
    @Transactional
    public Long createSchedule(Long memberId, Long clubId, ScheduleCreateRequest request) {
        findClubForMember(memberId, clubId);

        LocalDateTime start = LocalDateTime.of(request.scheduleDate(), request.startTime());
        if (start.isBefore(LocalDateTime.now(SEOUL))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "지난 시간에는 일정을 만들 수 없어요");
        }

        String memo = request.memo() == null || request.memo().isBlank() ? null : request.memo().trim();
        ClubSchedule schedule = clubScheduleRepository.save(ClubSchedule.create(clubId,
                request.scheduleDate(), request.startTime(), request.place().trim(), memo, memberId));
        // [추가]2026.12.26권성애 ★ 연결 ① 이벤트만 던짐 → 커밋이 성공하면 NotificationEventListener.onScheduleCreated 가 알림 스레드에서 실행
        eventPublisher.publishEvent(new ScheduleCreatedEvent(schedule.getClubScheduleId(), memberId));
        return schedule.getClubScheduleId();
    }

    // 07 — 다가오는 일정 (오늘 이후, 날짜 → 시간 순) + 일정마다 참석 인원 · 내 참석 · 참석자 이름
    @Transactional(readOnly = true)
    public List<ScheduleItemResponse> getUpcomingSchedule(Long memberId, Long clubId) {
        Club club = findClubForMember(memberId, clubId);
        LocalDateTime now = LocalDateTime.now(SEOUL);

        List<ClubSchedule> schedules = clubScheduleRepository.findUpcomingByClubId(clubId, now.toLocalDate());
        if (schedules.isEmpty()) {
            return List.of();
        }
        int memberCount = clubMemberRepository.findAllByClubId(clubId).size();

        // 참석을 한 번에 가져와 일정 번호별로 나누기 (참석 누른 순서)
        Map<Long, List<Attendance>> attendanceMap = attendanceRepository
                .findAllByClubScheduleIdIn(schedules.stream().map(ClubSchedule::getClubScheduleId).toList())
                .stream()
                .sorted(Comparator.comparing(Attendance::getAttendedAt))
                .collect(Collectors.groupingBy(Attendance::getClubScheduleId));

        // 닉네임이 필요한 회원 (만든 사람 + 참석자) 을 한 번에
        List<Long> memberIds = schedules.stream().map(ClubSchedule::getCreatedBy).collect(Collectors.toList());
        attendanceMap.values().forEach(list -> list.forEach(a -> memberIds.add(a.getMemberId())));
        Map<Long, String> nicknameMap = memberRepository.findAllById(memberIds.stream().distinct().toList())
                .stream()
                .collect(Collectors.toMap(Member::getMemberId, Member::getNickname));

        boolean leader = club.getLeaderId().equals(memberId);

        return schedules.stream()
                .map(s -> {
                    List<Attendance> attendances = attendanceMap.getOrDefault(s.getClubScheduleId(), List.of());
                    boolean attended = attendances.stream().anyMatch(a -> a.getMemberId().equals(memberId));
                    List<String> attendeeNicknames = attendances.stream()
                            .map(a -> nicknameMap.getOrDefault(a.getMemberId(), "(알 수 없음)"))
                            .toList();
                    return new ScheduleItemResponse(
                            s.getClubScheduleId(), s.getScheduleDate(), s.getStartTime(), s.getPlace(), s.getMemo(),
                            nicknameMap.getOrDefault(s.getCreatedBy(), "(알 수 없음)"),
                            attendances.size(), memberCount, attended,
                            s.getStartDateTime().isBefore(now),
                            leader || s.getCreatedBy().equals(memberId),
                            attendeeNicknames);
                })
                .toList();
    }

    // 07 — 일정 삭제: 일정 있는지(404) → 만든 사람 또는 모임장인지(403) → 삭제
    //   참석 줄은 DB 외래키 ON DELETE CASCADE 로 같이 지워짐
    @Transactional
    public void deleteSchedule(Long memberId, Long scheduleId) {
        ClubSchedule schedule = clubScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "일정이 없어요"));
        Club club = clubRepository.findById(schedule.getClubId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "모임이 없어요"));
        if (!schedule.getCreatedBy().equals(memberId) && !club.getLeaderId().equals(memberId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "만든 사람이나 모임장만 지울 수 있어요");
        }
        // [추가]2026.12.26권성애 지우기 전에 참석자 번호를 모아 둠 (CASCADE 로 참석 줄도 지워지므로)
        List<Long> attendeeIds = attendanceRepository.findAllByClubScheduleIdIn(List.of(scheduleId)).stream()
                .map(Attendance::getMemberId)
                .toList();
        clubScheduleRepository.delete(schedule);
        // [추가]2026.12.26권성애 커밋 뒤 참석했던 사람에게 일정 취소 알림
        eventPublisher.publishEvent(new ScheduleCanceledEvent(scheduleId, schedule.getClubId(),
                schedule.getScheduleDate(), schedule.getStartTime(), schedule.getPlace(), memberId, attendeeIds));
    }

    // 모임 있는지(404) → 멤버인지(403)
    private Club findClubForMember(Long memberId, Long clubId) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "모임이 없어요"));
        if (!clubMemberRepository.existsByClubIdAndMemberId(clubId, memberId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "모임 멤버만 볼 수 있어요");
        }
        return club;
    }
}
