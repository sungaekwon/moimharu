package com.moimharu.club;

import java.util.List;
import java.util.Optional;

import com.moimharu.club.entity.ClubMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// [추가]2026.12.25권성애 — club_member 읽기 · 쓰기
public interface ClubMemberRepository extends JpaRepository<ClubMember, Long> {

    // 이 회원이 이 모임 멤버인지 (07 상세 권한 확인)
    boolean existsByClubIdAndMemberId(Long clubId, Long memberId);

    // 모임 멤버 목록 (07 멤버 목록, 04 인원 수, 나중에 알림 받을 사람)
    List<ClubMember> findAllByClubId(Long clubId);

    // [추가]2026.12.28권성애 19번 모임 나가기 — 이 모임에서 나의 멤버 줄 (없으면 멤버 아님)
    Optional<ClubMember> findByClubIdAndMemberId(Long clubId, Long memberId);

    // [추가]2026.12.26권성애 11번 알림 — 이 모임 알림을 켠 멤버 번호 (종류별 칸은 NotificationService 에서 한 번 더 거름)
    //   @Param 이름 직접 (VS Code 실행은 -parameters 없이 컴파일)
    @Query("SELECT cm.memberId FROM ClubMember cm WHERE cm.clubId = :clubId AND cm.alarmOn = true")
    List<Long> findAlarmMemberIds(@Param("clubId") Long clubId);
}
