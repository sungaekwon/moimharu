package com.moimharu.daily;

import java.time.LocalDate;
import java.time.ZoneId;

import com.moimharu.daily.dto.HomeResponse;
import com.moimharu.member.MemberPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// [추가]2026.12.26권성애 — GET /api/home?date=2026-12-26 (03 홈 묶음). date 를 빼면 오늘
@RestController
@RequiredArgsConstructor
public class HomeController {

    private final HomeService homeService;

    @GetMapping("/api/home")
    public HomeResponse getHome(
            @AuthenticationPrincipal MemberPrincipal principal,
            // 이름("date")을 직접 적음 + '2026-12-26' 모양을 LocalDate 로
            @RequestParam(name = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate target = date != null ? date : LocalDate.now(ZoneId.of("Asia/Seoul"));
        return homeService.getHome(principal.getMemberId(), target);
    }
}
