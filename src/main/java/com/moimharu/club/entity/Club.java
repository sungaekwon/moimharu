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

// [추가]2026.12.25권성애 — club 테이블 (모임 하나당 한 줄)
//   다른 표와 같은 방식: 연관관계 대신 회원 번호(leader_id)를 Long 으로, 외래키는 DB(db/04_club.sql)에서
@Entity
@Table(name = "club",
        // 같은 모임장이 같은 이름의 모임을 두 번 만들 수 없음
        uniqueConstraints = @UniqueConstraint(name = "uk_club_leader_name", columnNames = {"leader_id", "name"}))
@Getter
// JPA 용 빈 생성자 (밖에서는 create 로만 만들기)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Club {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "club_id")
    private Long clubId;

    // 모임장 회원 번호 (member.member_id)
    @Column(name = "leader_id", nullable = false)
    private Long leaderId;

    @Column(name = "name", nullable = false, length = 30)
    private String name;

    // 모임 종류 — STRING: 순서 번호(0,1,2…)가 아니라 글자로 저장 (enum 순서가 바뀌어도 안전)
    //   JdbcTypeCode(VARCHAR): MySQL 의 ENUM 형이 아니라 VARCHAR 로 (서버 validate 와 맞추려고)
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "club_type", nullable = false, length = 20)
    private ClubType clubType;

    // 모임 소개 (빈칸 가능)
    @Column(name = "description", length = 200)
    private String description;

    // 초대 링크에 들어가는 무작위 코드 (9번에서 사용, 모임마다 다름)
    @Column(name = "invite_code", nullable = false, unique = true, length = 30)
    private String inviteCode;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 모임 만들기
    public static Club create(Long leaderId, String name, ClubType clubType, String description, String inviteCode) {
        Club club = new Club();
        club.leaderId = leaderId;
        club.name = name;
        club.clubType = clubType;
        club.description = description;
        club.inviteCode = inviteCode;
        club.createdAt = LocalDateTime.now();
        return club;
    }

    // [추가]2026.12.25권성애 초대 링크 다시 만들기 — 새 코드로 바꾸면 옛 링크는 더 이상 안 맞음
    public void changeInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }
}
