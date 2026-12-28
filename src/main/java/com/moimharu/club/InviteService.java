package com.moimharu.club;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;

import com.moimharu.club.dto.InviteInfoResponse;
import com.moimharu.club.entity.Club;
import com.moimharu.club.entity.ClubMember;
import com.moimharu.club.entity.ClubRegularDay;
import com.moimharu.club.entity.ClubRole;
import com.moimharu.member.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// [추가]2026.12.25권성애 — 초대 링크 업무 (12/15 설계: getInviteInfo · joinClub)
@Service
@RequiredArgsConstructor
public class InviteService {

    private final ClubRepository clubRepository;
    private final ClubMemberRepository clubMemberRepository;
    private final ClubRegularDayRepository clubRegularDayRepository;
    private final MemberRepository memberRepository;

    // 06-2 — 초대 코드로 모임 정보 (로그인 전에도). 코드가 틀리거나 바뀌었으면 404
    @Transactional(readOnly = true)
    public InviteInfoResponse getInviteInfo(String inviteCode) {
        Club club = findClub(inviteCode);
        List<DayOfWeek> regularDays = clubRegularDayRepository.findAllByClubId(club.getClubId()).stream()
                .map(ClubRegularDay::getDayOfWeek)
                .sorted()
                .toList();
        int memberCount = clubMemberRepository.findAllByClubId(club.getClubId()).size();
        String leaderNickname = memberRepository.findById(club.getLeaderId())
                .map(member -> member.getNickname())
                .orElse("(알 수 없음)");
        return new InviteInfoResponse(club.getName(), club.getClubType(), club.getDescription(),
                regularDays, memberCount, leaderNickname);
    }

    // 06-2 [가입하기] — MEMBER 로 등록. 이미 멤버면 가입하지 않고 alreadyJoined = true
    // @return {"clubId": 모임 번호, "alreadyJoined": true/false} → 리액트가 07 상세로 이동
    // [추가]2026.12.28권성애 19번 @Transactional 삭제 — 바깥 트랜잭션이 있으면 saveAndFlush 가 유니크에 걸릴 때
    //   catch 로 잡아도 바깥 트랜잭션에 "롤백만 가능" 표시가 남아 커밋 순간 500 (UnexpectedRollbackException)
    //   → 없애면 findClub · existsBy · saveAndFlush 가 각자 짧은 트랜잭션 → 실패한 저장 하나만 롤백되고 "이미 가입"으로 응답
    public Map<String, Object> joinClub(Long memberId, String inviteCode) {
        Club club = findClub(inviteCode);
        Long clubId = club.getClubId();

        if (clubMemberRepository.existsByClubIdAndMemberId(clubId, memberId)) {
            return Map.<String, Object>of("clubId", clubId, "alreadyJoined", true);
        }
        try {
            // saveAndFlush: 두 번 빠르게 눌러 유니크(uk_club_member)에 걸리면 여기서 잡힘
            clubMemberRepository.saveAndFlush(ClubMember.create(clubId, memberId, ClubRole.MEMBER));
        } catch (DataIntegrityViolationException e) {
            return Map.<String, Object>of("clubId", clubId, "alreadyJoined", true);
        }
        return Map.<String, Object>of("clubId", clubId, "alreadyJoined", false);
    }

    private Club findClub(String inviteCode) {
        return clubRepository.findByInviteCode(inviteCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "초대 링크가 맞지 않아요"));
    }
}
