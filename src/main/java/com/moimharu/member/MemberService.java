package com.moimharu.member;

import com.moimharu.member.dto.MemberResponse;
import com.moimharu.member.entity.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// [추가]2026.12.24권성애 — 회원 업무 (12/15 설계: getMember · findOrCreateByKakao)
//   updateAlarm · withdrawMember 는 12 내 정보 화면을 만들 때 추가
@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    // 회원 번호로 회원을 찾아 응답 DTO 로 바꿈
    @Transactional(readOnly = true)
    public MemberResponse getMember(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalStateException("회원을 찾을 수 없습니다: " + memberId));
        return new MemberResponse(
                member.getMemberId(),
                member.getNickname(),
                member.isClubAlarmOn(),
                member.isReviewAlarmOn(),
                member.getReviewAlarmTime());
    }

    // 카카오 회원 번호로 회원을 찾고, 없으면 새로 가입
    //   있으면 닉네임만 최신으로 맞춤 (트랜잭션 안이라 save 없이도 끝날 때 UPDATE 됨)
    @Transactional
    public Member findOrCreateByKakao(Long kakaoId, String nickname) {
        return memberRepository.findByKakaoId(kakaoId)
                .map(member -> {
                    if (!member.getNickname().equals(nickname)) {
                        member.changeNickname(nickname);
                    }
                    return member;
                })
                .orElseGet(() -> memberRepository.save(Member.create(kakaoId, nickname)));
    }
}
