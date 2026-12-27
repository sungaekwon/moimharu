package com.moimharu.record;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;

import com.moimharu.member.MemberPrincipal;
import com.moimharu.record.dto.RecordResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// [추가]2026.12.27권성애 — 내 기록 API (/api/record) — 로그인한 회원만, 내 것만
@RestController
@RequestMapping("/api/record")
@RequiredArgsConstructor
public class RecordController {

    private final RecordService recordService;

    // GET ?month=2026-12 — 월 달력 + 요약 (month 를 빼면 이번 달)
    //   YearMonth 는 '2026-12' 모양을 스프링이 바로 바꿔 줌 (잘못된 모양이면 400)
    @GetMapping
    public RecordResponse getMonthRecord(
            @AuthenticationPrincipal MemberPrincipal principal,
            @RequestParam(name = "month", required = false) YearMonth month) {
        YearMonth target = month != null ? month : YearMonth.now(ZoneId.of("Asia/Seoul"));
        return recordService.getMonthRecord(principal.getMemberId(), target);
    }

    // GET /day?date=2026-12-27 — 그날 상세
    @GetMapping("/day")
    public RecordResponse.RecordDayItem getDayRecord(
            @AuthenticationPrincipal MemberPrincipal principal,
            @RequestParam(name = "date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return recordService.getDayRecord(principal.getMemberId(), date);
    }
}
