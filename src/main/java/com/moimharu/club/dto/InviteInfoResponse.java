package com.moimharu.club.dto;

import java.time.DayOfWeek;
import java.util.List;

import com.moimharu.club.entity.ClubType;

// [추가]2026.12.25권성애 — GET /api/invite/{inviteCode} 응답 (06-2 초대 화면)
//   로그인 전에도 보이는 정보라 멤버 목록 · 초대 코드는 넣지 않음 (이름 · 종류 · 소개 · 요일 · 인원 · 모임장 닉네임만)
public record InviteInfoResponse(
        String name,
        ClubType clubType,
        String description,
        List<DayOfWeek> regularDays,
        int memberCount,
        String leaderNickname) {
}
