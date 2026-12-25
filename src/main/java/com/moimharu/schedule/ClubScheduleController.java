package com.moimharu.schedule;

import java.util.List;
import java.util.Map;

import com.moimharu.member.MemberPrincipal;
import com.moimharu.schedule.dto.ScheduleCreateRequest;
import com.moimharu.schedule.dto.ScheduleItemResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// [추가]2026.12.25권성애 — 일정 API — 로그인한 회원만 (SecurityConfig /api/**)
//   @PathVariable 이름은 모두 직접 적음 (VS Code 실행은 -parameters 없이 컴파일)
@RestController
@RequiredArgsConstructor
public class ClubScheduleController {

    private final ClubScheduleService clubScheduleService;

    // POST /api/club/{clubId}/schedule — 08 일정 만들기 → 201 + {"scheduleId": 새 번호}
    @PostMapping("/api/club/{clubId}/schedule")
    public ResponseEntity<Map<String, Long>> createSchedule(
            @AuthenticationPrincipal MemberPrincipal principal,
            @PathVariable("clubId") Long clubId,
            @Valid @RequestBody ScheduleCreateRequest request) {
        Long scheduleId = clubScheduleService.createSchedule(principal.getMemberId(), clubId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("scheduleId", scheduleId));
    }

    // GET /api/club/{clubId}/schedule — 07 다가오는 일정 (오늘 이후, 날짜순)
    @GetMapping("/api/club/{clubId}/schedule")
    public List<ScheduleItemResponse> getUpcomingSchedule(
            @AuthenticationPrincipal MemberPrincipal principal,
            @PathVariable("clubId") Long clubId) {
        return clubScheduleService.getUpcomingSchedule(principal.getMemberId(), clubId);
    }

    // DELETE /api/schedule/{scheduleId} — 07 일정 삭제 (만든 사람 · 모임장) → 204
    @DeleteMapping("/api/schedule/{scheduleId}")
    public ResponseEntity<Void> deleteSchedule(
            @AuthenticationPrincipal MemberPrincipal principal,
            @PathVariable("scheduleId") Long scheduleId) {
        clubScheduleService.deleteSchedule(principal.getMemberId(), scheduleId);
        return ResponseEntity.noContent().build();
    }
}
