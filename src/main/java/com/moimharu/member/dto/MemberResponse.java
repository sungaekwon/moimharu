package com.moimharu.member.dto;

import java.time.LocalTime;
import java.util.List;

import com.moimharu.member.entity.LoginProvider;
import com.moimharu.member.entity.MemberRole;

// [추가]2026.12.24권성애 — GET /api/member/me 응답 (로그인한 내 정보)
//   예) {"memberId":1,"nickname":"성애","clubAlarmOn":true,"reviewAlarmOn":true,"reviewAlarmTime":"22:00:00"}
// [추가]2026.12.26권성애 clubAlarmOn → newScheduleAlarmOn · attendAlarmOn · scheduleCancelAlarmOn (알림 종류별)
public record MemberResponse(
        Long memberId,
        String nickname,
        // [추가]2026.12.29권성애 20번 USER / ADMIN — 화면이 ADMIN 이면 운영 탭을 보여 줌 (서버도 /api/admin/** 를 따로 막음)
        MemberRole role,
        boolean newScheduleAlarmOn,
        boolean attendAlarmOn,
        boolean scheduleCancelAlarmOn,
        // [추가]2026.12.28권성애 19번 모임 나감 (모임장)
        boolean clubLeaveAlarmOn,
        boolean reviewAlarmOn,
        LocalTime reviewAlarmTime,
        // [추가]2026.12.27권성애 14번 내 정보 — 연결된 로그인 방법 ["KAKAO"] (나중에 계정 연결하면 여러 개)
        List<LoginProvider> loginProviders) {
}
