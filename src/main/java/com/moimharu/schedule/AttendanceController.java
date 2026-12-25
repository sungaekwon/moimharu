package com.moimharu.schedule;

import com.moimharu.member.MemberPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// [추가]2026.12.25권성애 — 참석 API (/api/schedule/{scheduleId}/attendance)
@RestController
@RequestMapping("/api/schedule/{scheduleId}/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    // POST — 참석하기 → 204 (409 = 이미 참석, 400 = 지난 일정)
    @PostMapping
    public ResponseEntity<Void> attend(
            @AuthenticationPrincipal MemberPrincipal principal,
            @PathVariable("scheduleId") Long scheduleId) {
        attendanceService.attend(principal.getMemberId(), scheduleId);
        return ResponseEntity.noContent().build();
    }

    // DELETE — 참석 취소 → 204 (400 = 지난 일정)
    @DeleteMapping
    public ResponseEntity<Void> cancelAttendance(
            @AuthenticationPrincipal MemberPrincipal principal,
            @PathVariable("scheduleId") Long scheduleId) {
        attendanceService.cancelAttendance(principal.getMemberId(), scheduleId);
        return ResponseEntity.noContent().build();
    }
}
