package com.moimharu.club.dto;

import java.time.DayOfWeek;
import java.util.List;

import com.moimharu.club.entity.ClubRole;
import com.moimharu.club.entity.ClubType;

// [추가]2026.12.25권성애 — GET /api/club 목록의 한 줄 (04 모임 카드)
//   다음 일정은 10번(일정) 때 추가
public record ClubSummaryResponse(
        Long clubId,
        String name,
        ClubType clubType,
        // 이 모임에서 내 역할 (LEADER 면 카드에 "모임장")
        ClubRole myRole,
        int memberCount,
        List<DayOfWeek> regularDays) {
}
