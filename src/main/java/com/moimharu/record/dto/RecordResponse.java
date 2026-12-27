package com.moimharu.record.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.moimharu.daily.dto.DailyTaskResponse;
import com.moimharu.daily.dto.HomeResponse;
import com.moimharu.daily.entity.Mood;

// [추가]2026.12.27권성애 — GET /api/record?month=2026-12 응답 (내 기록 화면을 한 번에)
public record RecordResponse(
                // 보고 있는 달 "2026-12"
                String month,
                // 가입한 달 "2026-12" — 이 달보다 앞으로는 ‹ 를 막음
                String firstMonth,
                // [추가]2026.12.27권성애 이번 달과 할 일이 있는 마지막 달 중 늦은 달 "2027-02" — 이 달보다 뒤로는 › 를 막음
                String lastMonth,
                // 이번 달 요약 (오늘까지만 셈 — 미리 적어 둔 할 일은 빼고)
                int doneRate, // 할 일 완료율 % (할 일이 없으면 0)
                int reviewCount, // 돌아보기 쓴 날 수
                int attendCount, // 모임 참석 횟수
                // [추가]2026.12.27권성애 기분별 쓴 날 수 {"GREAT":0, "GOOD":1, "SOSO":1, "BAD":0,
                // "TIRED":0} (5개 늘 같은 순서)
                Map<Mood, Integer> moodCount,
                // 1일 ~ 말일 (달력 칸)
                List<RecordDayItem> days) {

        // 날짜 하나 — 달력 칸에서는 위 6개만, GET /api/record/day?date= 상세에서는 tasks · schedules 까지
        public record RecordDayItem(
                        LocalDate date,
                        int doneCount,
                        int totalCount,
                        Mood mood, // 안 썼으면 null
                        String memo,
                        int attendCount,
                        // 상세에서만 채움 (달력에서는 null — 한 달치 할 일 제목을 다 보내지 않게)
                        List<DailyTaskResponse> tasks,
                        List<HomeResponse.TomorrowScheduleItem> schedules) {
        }
}
