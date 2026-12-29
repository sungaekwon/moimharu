package com.moimharu.member;

import java.time.LocalTime;
import java.util.List;

import com.moimharu.member.dto.MemberAlarmRequest;
import com.moimharu.member.dto.MemberResponse;
import com.moimharu.member.entity.LoginProvider;
import com.moimharu.member.entity.Member;
import com.moimharu.member.entity.MemberLogin;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// [추가]2026.12.24권성애 — 회원 업무 (12/15 설계: getMember · findOrCreateByKakao)
//   [추가]2026.12.27권성애 14번 화면 12 내 정보: changeAlarm (설계의 updateAlarm), withdrawMember 는 나중에
@Service
@RequiredArgsConstructor
public class MemberService {

    // [추가]2026.12.27권성애 돌아보기 알림 시각은 이 4개만 (스케줄러가 20 ~ 23시 정각에 돎)
    private static final List<LocalTime> REVIEW_ALARM_TIMES =
            List.of(LocalTime.of(20, 0), LocalTime.of(21, 0), LocalTime.of(22, 0), LocalTime.of(23, 0));

    private final MemberRepository memberRepository;
    // [추가]2026.12.25권성애 로그인 방법(카카오 · 구글 · 네이버) 표
    private final MemberLoginRepository memberLoginRepository;

    // 회원 번호로 회원을 찾아 응답 DTO 로 바꿈
    @Transactional(readOnly = true)
    public MemberResponse getMember(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalStateException("회원을 찾을 수 없습니다: " + memberId));
        return new MemberResponse(
                member.getMemberId(),
                member.getNickname(),
                // [추가]2026.12.29권성애 20번
                member.getRole(),
                // [추가]2026.12.26권성애 알림 종류별 3칸
                member.isNewScheduleAlarmOn(),
                member.isAttendAlarmOn(),
                member.isScheduleCancelAlarmOn(),
                // [추가]2026.12.28권성애 19번
                member.isClubLeaveAlarmOn(),
                member.isReviewAlarmOn(),
                member.getReviewAlarmTime(),
                // [추가]2026.12.27권성애 연결된 로그인 방법
                memberLoginRepository.findAllByMemberIdOrderByCreatedAt(memberId).stream()
                        .map(MemberLogin::getProvider)
                        .toList());
    }

    // [추가]2026.12.27권성애 알림 설정 저장: 시간이 4개 중 하나인지(400) → 저장 (스위치를 하나 바꿔도 전체를 보냄)
    @Transactional
    public void changeAlarm(Long memberId, MemberAlarmRequest request) {
        if (!REVIEW_ALARM_TIMES.contains(request.reviewAlarmTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "돌아보기 알림 시간은 오후 8 · 9 · 10 · 11시 중에서 골라요");
        }
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "회원 정보가 없어요"));
        // 트랜잭션 안이라 변경 감지로 UPDATE
        // [추가]2026.12.28권성애 19번 clubLeaveAlarmOn 추가
        member.changeAlarm(request.newScheduleAlarmOn(), request.attendAlarmOn(), request.scheduleCancelAlarmOn(),
                request.clubLeaveAlarmOn(), request.reviewAlarmOn(), request.reviewAlarmTime());
    }

    // [추가]2026.12.25권성애 findOrCreateByKakao → findOrCreateBySocial (카카오 · 구글 · 네이버 공통)
    // 로그인한 곳 + 그곳 회원 번호로 찾고, 없으면 새로 가입 (회원 한 줄 + 로그인 방법 한 줄)
    //   있으면 닉네임만 최신으로 맞춤 (트랜잭션 안이라 save 없이도 끝날 때 UPDATE 됨)
    @Transactional
    public Member findOrCreateBySocial(LoginProvider provider, String providerId, String nickname) {
        return memberLoginRepository.findByProviderAndProviderId(provider, providerId)
                .map(login -> {
                    Member member = memberRepository.findById(login.getMemberId())
                            .orElseThrow(() -> new IllegalStateException("회원을 찾을 수 없습니다: " + login.getMemberId()));
                    if (!member.getNickname().equals(nickname)) {
                        member.changeNickname(nickname);
                    }
                    return member;
                })
                .orElseGet(() -> {
                    // 처음 온 사람: 회원 먼저 저장(번호 생김) → 그 번호로 로그인 방법 저장
                    Member member = memberRepository.save(Member.create(nickname));
                    memberLoginRepository.save(MemberLogin.create(member.getMemberId(), provider, providerId));
                    return member;
                });
    }
}
