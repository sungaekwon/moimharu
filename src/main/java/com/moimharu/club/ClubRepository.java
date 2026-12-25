package com.moimharu.club;

import java.util.List;
import java.util.Optional;

import com.moimharu.club.entity.Club;
import com.moimharu.club.entity.ClubType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// [추가]2026.12.25권성애 — club 읽기 · 쓰기
public interface ClubRepository extends JpaRepository<Club, Long> {

    // 같은 모임장이 같은 이름을 이미 만들었는지 (먼저 안내용, 최종 방어는 DB 유니크)
    boolean existsByLeaderIdAndName(Long leaderId, String name);

    // 내가 멤버인 모임 목록 (club_member 에 내 줄이 있는 모임) — 최근에 만든 순
    //   type 이 null 이면 전체, 있으면 그 종류만 (04 화면 칩)
    @Query("""
            SELECT c FROM Club c
            WHERE c.clubId IN (SELECT cm.clubId FROM ClubMember cm WHERE cm.memberId = :memberId)
              AND (:type IS NULL OR c.clubType = :type)
            ORDER BY c.createdAt DESC
            """)
    List<Club> findClubListByMemberId(@Param("memberId") Long memberId, @Param("type") ClubType type);

    // [추가]2026.12.25권성애 초대 코드로 모임 찾기 (06-2 초대 화면 · 가입)
    Optional<Club> findByInviteCode(String inviteCode);
}
