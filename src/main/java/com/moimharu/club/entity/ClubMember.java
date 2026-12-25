package com.moimharu.club.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// [추가]2026.12.25권성애 — club_member 테이블 (모임 · 회원 한 쌍당 한 줄)
@Entity
@Table(name = "club_member",
        // 같은 모임에 같은 회원이 두 번 들어갈 수 없음
        uniqueConstraints = @UniqueConstraint(name = "uk_club_member", columnNames = {"club_id", "member_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClubMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "club_member_id")
    private Long clubMemberId;

    @Column(name = "club_id", nullable = false)
    private Long clubId;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    // LEADER / MEMBER
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "role", nullable = false, length = 10)
    private ClubRole role;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    // 모임에 회원 넣기 (모임 만들 때 LEADER, 초대 링크로 들어올 때 MEMBER)
    public static ClubMember create(Long clubId, Long memberId, ClubRole role) {
        ClubMember clubMember = new ClubMember();
        clubMember.clubId = clubId;
        clubMember.memberId = memberId;
        clubMember.role = role;
        clubMember.joinedAt = LocalDateTime.now();
        return clubMember;
    }
}
