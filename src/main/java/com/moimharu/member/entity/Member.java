package com.moimharu.member.entity;

import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// [추가]2026.12.24권성애 — member 테이블 (카카오 로그인한 사람 한 명당 한 줄)
// 12/15 설계 그대로: member_id, kakao_id(유니크), nickname, 알림 설정 3개, created_at
@Entity
@Table(name = "member")
@Getter
// JPA 용 빈 생성자 (밖에서는 create 로만 만들기)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    private Long memberId;

    // 카카오 회원 번호 (카카오가 주는 고유 숫자) — 같은 카카오 계정이 두 번 가입되지 않게 유니크
    @Column(name = "kakao_id", nullable = false, unique = true)
    private Long kakaoId;

    // 카카오 닉네임 (다시 로그인할 때 바뀌었으면 맞춤)
    @Column(name = "nickname", nullable = false, length = 50)
    private String nickname;

    // 모임 알림 (참석 · 새 일정) 받기 — 기본 켜짐
    @Column(name = "club_alarm_on", nullable = false)
    private boolean clubAlarmOn;

    // 하루 돌아보기 알림 받기 — 기본 켜짐
    @Column(name = "review_alarm_on", nullable = false)
    private boolean reviewAlarmOn;

    // 하루 돌아보기 알림 시각 — 기본 오후 10시
    @Column(name = "review_alarm_time", nullable = false)
    private LocalTime reviewAlarmTime;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 처음 카카오 로그인할 때 회원 만들기 (알림은 기본값으로)
    public static Member create(Long kakaoId, String nickname) {
        Member member = new Member();
        member.kakaoId = kakaoId;
        member.nickname = nickname;
        member.clubAlarmOn = true;
        member.reviewAlarmOn = true;
        member.reviewAlarmTime = LocalTime.of(22, 0);
        member.createdAt = LocalDateTime.now();
        return member;
    }

    // 다시 로그인할 때 카카오 닉네임이 바뀌었으면 맞추기
    public void changeNickname(String nickname) {
        this.nickname = nickname;
    }
}
