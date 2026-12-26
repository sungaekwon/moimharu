package com.moimharu.club.dto;

import java.time.DayOfWeek;
import java.util.List;

import com.moimharu.club.entity.ClubRole;
import com.moimharu.club.entity.ClubType;

// [추가]2026.12.25권성애 — GET /api/club/{clubId} 응답 (07 모임 상세)
//   다가오는 일정 · 참석 수는 10번(일정) 때 추가
public record ClubDetailResponse(
        Long clubId,
        String name,
        ClubType clubType,
        String description,
        ClubRole myRole,
        // 초대 코드 — 모임장에게만 보여 줌 (멤버에게는 null), 9번 초대 링크에서 사용
        String inviteCode,
        List<DayOfWeek> regularDays,
        List<MemberItem> members,
        // [추가]2026.12.26권성애 내가 이 모임 알림을 켰는지 (07 상세 스위치)
        boolean myAlarmOn) {

    // 멤버 목록 한 줄 (모임장이 맨 위)
    public record MemberItem(Long memberId, String nickname, ClubRole role) {
    }
}
