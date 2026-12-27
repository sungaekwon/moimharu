package com.moimharu.daily.dto;

import java.time.LocalDate;

import com.moimharu.daily.entity.Mood;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// [추가]2026.12.27권성애 — PUT /api/daily-review 요청 (처음 쓰기 · 고치기 같은 모양)
//   예) {"reviewDate": "2026-12-27", "mood": "GOOD", "memo": "아침산책 다녀와서 개운했다"}
public record DailyReviewRequest(
        @NotNull LocalDate reviewDate,
        // 없는 이름(예: "HAPPY")을 보내면 JSON 읽기에서 400
        @NotNull Mood mood,
        // 선택, 200자까지
        @Size(max = 200) String memo) {
}
