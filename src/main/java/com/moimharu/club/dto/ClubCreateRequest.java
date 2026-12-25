package com.moimharu.club.dto;

import java.time.DayOfWeek;
import java.util.List;

import com.moimharu.club.entity.ClubType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// [추가]2026.12.25권성애 — POST /api/club 요청 (05 모임 만들기)
//   예) {"name":"아침 산책","clubType":"WORKOUT","description":"7시 정문","regularDays":["MONDAY","WEDNESDAY"]}
public record ClubCreateRequest(
        // 모임 이름 1~30자
        @NotBlank @Size(max = 30) String name,
        // 종류 6가지 중 하나 (다른 글자면 400)
        @NotNull ClubType clubType,
        // 소개 (빈칸 가능) 200자까지
        @Size(max = 200) String description,
        // 정기 요일 (없으면 빈 목록, 최대 7개)
        @Size(max = 7) List<DayOfWeek> regularDays) {
}
