package com.moimharu.daily;

import java.time.LocalDate;
import java.time.ZoneId;

import com.moimharu.daily.dto.DailyReviewRequest;
import com.moimharu.daily.dto.DailyReviewResponse;
import com.moimharu.member.MemberPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// [추가]2026.12.27권성애 — 하루 돌아보기 API (/api/daily-review) — 로그인한 회원만, 내 것만
@RestController
@RequestMapping("/api/daily-review")
@RequiredArgsConstructor
public class DailyReviewController {

    private final DailyReviewService dailyReviewService;

    // GET ?date=2026-12-27 — 그날 돌아보기 (date 를 빼면 오늘)
    @GetMapping
    public DailyReviewResponse getReview(
            @AuthenticationPrincipal MemberPrincipal principal,
            // 이름("date")을 직접 적음 (VS Code 실행은 -parameters 없이 컴파일)
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate target = date != null ? date : LocalDate.now(ZoneId.of("Asia/Seoul"));
        return dailyReviewService.getReview(principal.getMemberId(), target);
    }

    // PUT — 쓰기 · 고치기 한 번에 (같은 날 몇 번을 보내도 결과는 한 줄 → PUT) → 204
    @PutMapping
    public ResponseEntity<Void> saveReview(
            @AuthenticationPrincipal MemberPrincipal principal,
            @Valid @RequestBody DailyReviewRequest request) {
        dailyReviewService.saveReview(principal.getMemberId(), request);
        return ResponseEntity.noContent().build();
    }
}
