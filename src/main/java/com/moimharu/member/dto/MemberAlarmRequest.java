package com.moimharu.member.dto;

import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;

// [추가]2026.12.27권성애 — PATCH /api/member/me/alarm 요청 (화면 12 내 정보의 알림 설정 전체)
//   예) {"newScheduleAlarmOn":true,"attendAlarmOn":true,"scheduleCancelAlarmOn":false,
//        "reviewAlarmOn":true,"reviewAlarmTime":"22:00"}
//   스위치 하나만 바꿔도 다섯 칸을 모두 보냄 (빠진 칸이 생기지 않게)
public record MemberAlarmRequest(
        @NotNull Boolean newScheduleAlarmOn,
        @NotNull Boolean attendAlarmOn,
        @NotNull Boolean scheduleCancelAlarmOn,
        @NotNull Boolean reviewAlarmOn,
        // "22:00" — 오후 8 · 9 · 10 · 11시만 (서비스에서 확인)
        @NotNull LocalTime reviewAlarmTime) {
}
