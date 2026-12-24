package com.moimharu.member.dto;

import java.time.LocalTime;

// [추가]2026.12.24권성애 — GET /api/member/me 응답 (로그인한 내 정보)
//   예) {"memberId":1,"nickname":"성애","clubAlarmOn":true,"reviewAlarmOn":true,"reviewAlarmTime":"22:00:00"}
public record MemberResponse(
        Long memberId,
        String nickname,
        boolean clubAlarmOn,
        boolean reviewAlarmOn,
        LocalTime reviewAlarmTime) {
}
