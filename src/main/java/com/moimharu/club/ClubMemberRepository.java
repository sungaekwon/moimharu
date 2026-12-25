package com.moimharu.club;

import java.util.List;

import com.moimharu.club.entity.ClubMember;
import org.springframework.data.jpa.repository.JpaRepository;

// [추가]2026.12.25권성애 — club_member 읽기 · 쓰기
public interface ClubMemberRepository extends JpaRepository<ClubMember, Long> {

    // 이 회원이 이 모임 멤버인지 (07 상세 권한 확인)
    boolean existsByClubIdAndMemberId(Long clubId, Long memberId);

    // 모임 멤버 목록 (07 멤버 목록, 04 인원 수, 나중에 알림 받을 사람)
    List<ClubMember> findAllByClubId(Long clubId);
}
