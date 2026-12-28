package com.moimharu.club;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.moimharu.club.dto.ClubCreateRequest;
import com.moimharu.club.dto.ClubDetailResponse;
import com.moimharu.club.dto.ClubSummaryResponse;
import com.moimharu.club.entity.Club;
import com.moimharu.club.entity.ClubMember;
import com.moimharu.club.entity.ClubRegularDay;
import com.moimharu.club.entity.ClubRole;
import com.moimharu.club.entity.ClubType;
import com.moimharu.club.event.ClubLeftEvent;
import com.moimharu.member.MemberRepository;
import com.moimharu.member.entity.Member;
import com.moimharu.schedule.AttendanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// [추가]2026.12.25권성애 — 모임 업무 (12/15 설계: getClubList · createClub · getClubDetail)
//   오류는 ResponseStatusException 으로: 409 이름 중복 / 403 멤버 아님 / 404 모임 없음
@Service
@RequiredArgsConstructor
public class ClubService {

    private final ClubRepository clubRepository;
    private final ClubMemberRepository clubMemberRepository;
    private final ClubRegularDayRepository clubRegularDayRepository;
    private final MemberRepository memberRepository;
    private final InviteCodeGenerator inviteCodeGenerator;
    // [추가]2026.12.28권성애 19번 모임 나가기 — 오늘 이후 참석 지우기 · 모임장 알림 이벤트
    private final AttendanceRepository attendanceRepository;
    private final ApplicationEventPublisher eventPublisher;

    // 04 — 내가 속한 모임 목록 (type 이 null 이면 전체)
    @Transactional(readOnly = true)
    public List<ClubSummaryResponse> getClubList(Long memberId, ClubType type) {
        List<Club> clubs = clubRepository.findClubListByMemberId(memberId, type);
        return clubs.stream()
                .map(club -> {
                    List<ClubMember> members = clubMemberRepository.findAllByClubId(club.getClubId());
                    // 이 모임에서 내 역할
                    ClubRole myRole = members.stream()
                            .filter(cm -> cm.getMemberId().equals(memberId))
                            .map(ClubMember::getRole)
                            .findFirst()
                            .orElse(ClubRole.MEMBER);
                    return new ClubSummaryResponse(club.getClubId(), club.getName(), club.getClubType(),
                            myRole, members.size(), getRegularDays(club.getClubId()));
                })
                .toList();
    }

    // 05 — 모임 만들기: 모임 저장 → 정기 요일 → 만든 사람을 LEADER 로 (한 트랜잭션: 하나라도 실패하면 전부 취소)
    // @return 새 모임 번호 (리액트가 07 상세로 이동)
    @Transactional
    public Long createClub(Long memberId, ClubCreateRequest request) {
        String name = request.name().trim();

        // 이름 중복 먼저 확인 → 친절한 409
        if (clubRepository.existsByLeaderIdAndName(memberId, name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 같은 이름의 모임이 있어요");
        }

        String description = request.description() == null || request.description().isBlank()
                ? null : request.description().trim();
        Club club;
        try {
            // saveAndFlush: 바로 INSERT → 동시에 두 번 눌러 유니크에 걸려도 여기서 잡힘
            club = clubRepository.saveAndFlush(
                    Club.create(memberId, name, request.clubType(), description, inviteCodeGenerator.generate()));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 같은 이름의 모임이 있어요");
        }

        Long clubId = club.getClubId();

        // 정기 요일 — distinct: 같은 요일이 두 번 와도 한 번만
        if (request.regularDays() != null) {
            request.regularDays().stream()
                    .distinct()
                    .forEach(day -> clubRegularDayRepository.save(ClubRegularDay.create(clubId, day)));
        }

        // 만든 사람 = 모임장
        clubMemberRepository.save(ClubMember.create(clubId, memberId, ClubRole.LEADER));
        return clubId;
    }

    // 07 — 모임 상세: 모임 있는지(404) → 멤버인지(403) → 정보 · 요일 · 멤버
    @Transactional(readOnly = true)
    public ClubDetailResponse getClubDetail(Long memberId, Long clubId) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "모임이 없어요"));
        if (!clubMemberRepository.existsByClubIdAndMemberId(clubId, memberId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "모임 멤버만 볼 수 있어요");
        }

        List<ClubMember> clubMembers = clubMemberRepository.findAllByClubId(clubId);
        // 멤버 닉네임을 한 번에 가져오기 (회원 번호 → 회원)
        Map<Long, Member> memberMap = memberRepository.findAllById(
                        clubMembers.stream().map(ClubMember::getMemberId).toList())
                .stream()
                .collect(Collectors.toMap(Member::getMemberId, Function.identity()));

        List<ClubDetailResponse.MemberItem> members = clubMembers.stream()
                // 모임장 먼저, 그다음 들어온 순서
                .sorted(Comparator.comparing((ClubMember cm) -> cm.getRole() != ClubRole.LEADER)
                        .thenComparing(ClubMember::getJoinedAt))
                .map(cm -> new ClubDetailResponse.MemberItem(cm.getMemberId(),
                        memberMap.containsKey(cm.getMemberId()) ? memberMap.get(cm.getMemberId()).getNickname() : "(알 수 없음)",
                        cm.getRole()))
                .toList();

        ClubRole myRole = club.getLeaderId().equals(memberId) ? ClubRole.LEADER : ClubRole.MEMBER;
        // 초대 코드는 모임장에게만
        String inviteCode = myRole == ClubRole.LEADER ? club.getInviteCode() : null;

        // [추가]2026.12.26권성애 내 이 모임 알림 켜짐 여부
        boolean myAlarmOn = clubMembers.stream()
                .filter(cm -> cm.getMemberId().equals(memberId))
                .findFirst()
                .map(ClubMember::isAlarmOn)
                .orElse(false);

        return new ClubDetailResponse(club.getClubId(), club.getName(), club.getClubType(), club.getDescription(),
                myRole, inviteCode, getRegularDays(clubId), members, myAlarmOn);
    }

    // [추가]2026.12.26권성애 이 모임 알림 켜기 · 끄기 — 멤버인지(403) → 내 줄만 바꿈 (멤버 누구나 자기 것만)
    @Transactional
    public void changeClubAlarm(Long memberId, Long clubId, boolean alarmOn) {
        ClubMember clubMember = clubMemberRepository.findAllByClubId(clubId).stream()
                .filter(cm -> cm.getMemberId().equals(memberId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "모임 멤버만 바꿀 수 있어요"));
        // 트랜잭션 안이라 save 없이도 끝날 때 UPDATE 됨 (변경 감지)
        clubMember.changeAlarm(alarmOn);
    }

    // [추가]2026.12.25권성애 06-1 초대 링크 다시 만들기 — 모임 있는지(404) → 모임장인지(403) → 새 코드
    // @return 새 초대 코드
    @Transactional
    public String renewInviteCode(Long memberId, Long clubId) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "모임이 없어요"));
        if (!club.getLeaderId().equals(memberId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "모임장만 초대 링크를 바꿀 수 있어요");
        }
        // 트랜잭션 안이라 save 없이도 끝날 때 UPDATE 됨 (변경 감지)
        club.changeInviteCode(inviteCodeGenerator.generate());
        return club.getInviteCode();
    }

    // [추가]2026.12.28권성애 19번 모임 나가기 — 모임 있는지(404) → 모임장이면 못 나감(400) → 멤버인지(404)
    //   → 오늘 이후 일정의 내 참석 지우기 → 내 멤버 줄 지우기 (이 모임 알림 설정도 같이 사라짐) → 모임장 알림 이벤트
    //   한 트랜잭션: 하나라도 실패하면 전부 취소. 알림은 커밋된 뒤 알림 스레드에서 (나가기 응답을 기다리게 하지 않음)
    //   다시 들어오려면 초대 링크로 다시 가입
    @Transactional
    public void leaveClub(Long memberId, Long clubId) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "모임이 없어요"));
        if (club.getLeaderId().equals(memberId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "모임장은 나갈 수 없어요");
        }
        ClubMember clubMember = clubMemberRepository.findByClubIdAndMemberId(clubId, memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "이미 이 모임의 멤버가 아니에요"));

        attendanceRepository.deleteFutureByClubIdAndMemberId(clubId, memberId, LocalDate.now(ZoneId.of("Asia/Seoul")));
        clubMemberRepository.delete(clubMember);

        // 닉네임은 지금 넣어 둠 (알림 스레드는 커밋 뒤에 돌아서 그때 다시 찾지 않아도 되게)
        String nickname = memberRepository.findById(memberId).map(Member::getNickname).orElse("멤버");
        eventPublisher.publishEvent(new ClubLeftEvent(clubId, club.getLeaderId(), memberId, nickname));
    }

    // 정기 요일을 월 → 일 순서로
    private List<DayOfWeek> getRegularDays(Long clubId) {
        return clubRegularDayRepository.findAllByClubId(clubId).stream()
                .map(ClubRegularDay::getDayOfWeek)
                .sorted()
                .toList();
    }
}
