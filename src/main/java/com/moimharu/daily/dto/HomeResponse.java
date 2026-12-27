package com.moimharu.daily.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.moimharu.daily.entity.Mood;

// [추가]2026.12.26권성애 — GET /api/home?date= 응답 (03 홈을 한 번에)
public record HomeResponse(
        // 고른 날짜
        LocalDate date,
        // 그날 할 일 (아침 → 점심 → 저녁 → 하루 종일, 같은 칸 안에서 완료는 아래, 그다음 만든 순서)
        List<DailyTaskResponse> tasks,
        // 진행률 "2 / 5 완료"
        int doneCount,
        int totalCount,
        // 고른 날짜가 들어 있는 한 주(월 ~ 일) 중 할 일이 있는 날짜 → 날짜 칸의 점
        List<LocalDate> taskDates,
        // 내 모임들의 내일 일정 (홈 날짜와 상관없이 늘 '내일' 기준)
        List<TomorrowScheduleItem> tomorrowSchedules,
        // [추가]2026.12.27권성애 13번 고른 날짜의 돌아보기 (안 썼으면 둘 다 null) → 홈 "오늘 돌아보기" 카드
        Mood reviewMood,
        String reviewMemo) {

    // 내일 모임 한 줄
    // [추가]2026.12.27권성애 13번 기록의 "그날 참석한 모임"도 같은 모양이라 같이 씀  예) 아침산책 · 12/27(일) 오전 7:00 · 가야공원 정문 앞
    public record TomorrowScheduleItem(Long clubId, String clubName, Long scheduleId,
                                       LocalDate scheduleDate, LocalTime startTime, String place) {
    }
}
