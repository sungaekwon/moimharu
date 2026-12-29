package com.moimharu.member.entity;

import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// [추가]2026.12.24권성애 — member 테이블 (카카오 로그인한 사람 한 명당 한 줄)
// 12/15 설계 그대로: member_id, kakao_id(유니크), nickname, 알림 설정 3개, created_at
// [추가]2026.12.25권성애 kakao_id 칸 삭제 → 로그인 방법(카카오 · 구글 · 네이버)은 member_login 표로 (회원 1 : 로그인 방법 N)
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

    // 닉네임 (로그인한 곳의 닉네임 · 이름, 다시 로그인할 때 바뀌었으면 맞춤)
    @Column(name = "nickname", nullable = false, length = 50)
    private String nickname;

    // [추가]2026.12.29권성애 20번 역할 USER / ADMIN (운영자는 DB 에서 UPDATE 로만 바꿈, 가입하면 USER)
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "role", nullable = false, length = 10)
    private MemberRole role;

    // [추가]2026.12.26권성애 모임 알림 한 칸(club_alarm_on) → 알림 종류별 3칸 (받고 싶은 알림만, 기본 켜짐)
    //   켜고 끄는 화면은 12 내 정보 단계
    // 새 일정 알림 받기
    @Column(name = "new_schedule_alarm_on", nullable = false)
    private boolean newScheduleAlarmOn;

    // 참석 알림 받기
    @Column(name = "attend_alarm_on", nullable = false)
    private boolean attendAlarmOn;

    // 일정 취소 알림 받기
    @Column(name = "schedule_cancel_alarm_on", nullable = false)
    private boolean scheduleCancelAlarmOn;

    // [추가]2026.12.28권성애 19번 모임 나감 알림 받기 (내가 모임장인 모임에서 누가 나가면) — 기본 켜짐
    @Column(name = "club_leave_alarm_on", nullable = false)
    private boolean clubLeaveAlarmOn;

    // 하루 돌아보기 알림 받기 — 기본 켜짐
    @Column(name = "review_alarm_on", nullable = false)
    private boolean reviewAlarmOn;

    // 하루 돌아보기 알림 시각 — 기본 오후 10시
    @Column(name = "review_alarm_time", nullable = false)
    private LocalTime reviewAlarmTime;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // [추가]2026.12.28권성애 17번 마지막으로 앱을 쓴 시각 (하루 첫 요청 때만 갱신) — "오늘 쓴 사람" 세기
    @Column(name = "last_seen_at")
    private LocalDateTime lastSeenAt;

    // 처음 로그인할 때 회원 만들기 (알림은 기본값으로)
    // [추가]2026.12.25권성애 kakaoId 를 받지 않음 (로그인 방법은 MemberLogin 에 따로 저장)
    public static Member create(String nickname) {
        Member member = new Member();
        member.nickname = nickname;
        // [추가]2026.12.29권성애 20번
        member.role = MemberRole.USER;
        // [추가]2026.12.26권성애 알림 종류별 3칸 모두 켜짐으로 시작
        member.newScheduleAlarmOn = true;
        member.attendAlarmOn = true;
        member.scheduleCancelAlarmOn = true;
        // [추가]2026.12.28권성애 19번
        member.clubLeaveAlarmOn = true;
        member.reviewAlarmOn = true;
        member.reviewAlarmTime = LocalTime.of(22, 0);
        member.createdAt = LocalDateTime.now();
        return member;
    }

    // [추가]2026.12.28권성애 17번 오늘 처음 쓴 시각 적기 (RequestIdFilter 가 하루 한 번 부름)
    public void touchLastSeen() {
        this.lastSeenAt = LocalDateTime.now();
    }

    // [추가]2026.12.27권성애 14번 화면 12 내 정보 — 알림 설정 저장 (스위치 4개 + 돌아보기 시간)
    // [추가]2026.12.28권성애 19번 clubLeaveAlarmOn 인자 추가 (일정 취소 다음 자리)
    public void changeAlarm(boolean newScheduleAlarmOn, boolean attendAlarmOn, boolean scheduleCancelAlarmOn,
                            boolean clubLeaveAlarmOn, boolean reviewAlarmOn, LocalTime reviewAlarmTime) {
        this.newScheduleAlarmOn = newScheduleAlarmOn;
        this.attendAlarmOn = attendAlarmOn;
        this.scheduleCancelAlarmOn = scheduleCancelAlarmOn;
        this.clubLeaveAlarmOn = clubLeaveAlarmOn;
        this.reviewAlarmOn = reviewAlarmOn;
        this.reviewAlarmTime = reviewAlarmTime;
    }

    // 다시 로그인할 때 닉네임이 바뀌었으면 맞추기
    public void changeNickname(String nickname) {
        this.nickname = nickname;
    }
}
