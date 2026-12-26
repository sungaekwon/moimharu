package com.moimharu.member;

import com.moimharu.member.dto.MemberResponse;
import com.moimharu.member.entity.LoginProvider;
import com.moimharu.member.entity.Member;
import com.moimharu.member.entity.MemberLogin;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// [추가]2026.12.24권성애 — 회원 업무 (12/15 설계: getMember · findOrCreateByKakao)
//   updateAlarm · withdrawMember 는 12 내 정보 화면을 만들 때 추가
@Service
@RequiredArgsConstructor
public class MemberService {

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
                // [추가]2026.12.26권성애 알림 종류별 3칸
                member.isNewScheduleAlarmOn(),
                member.isAttendAlarmOn(),
                member.isScheduleCancelAlarmOn(),
                member.isReviewAlarmOn(),
                member.getReviewAlarmTime());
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
