package com.moimharu.schedule.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// [추가]2026.12.25권성애 — GET /api/club/{clubId}/schedule 응답 한 줄 (07 다가오는 일정)
public record ScheduleItemResponse(
        Long scheduleId,
        LocalDate scheduleDate,
        LocalTime startTime,
        String place,
        String memo,
        String createdByNickname,
        // 참석 2 / 3명 의 2
        int attendCount,
        // 참석 2 / 3명 의 3 (모임 멤버 수)
        int memberCount,
        // 내가 참석했는지 → [참석하기] / [참석 완료 · 취소]
        boolean attended,
        // 시간이 지난 일정인지 → 참석 · 취소 버튼 숨김
        boolean past,
        // 지울 수 있는지 (만든 사람 · 모임장)
        boolean canDelete,
        // 참석자 닉네임 (참석 누른 순서) — "참석 2 / 3명"을 누르면 펼쳐짐
        List<String> attendeeNicknames) {
}
