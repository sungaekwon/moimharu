package com.moimharu.daily;

import java.util.Map;

import com.moimharu.daily.dto.DailyTaskCreateRequest;
import com.moimharu.daily.dto.DailyTaskDoneRequest;
import com.moimharu.member.MemberPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// [추가]2026.12.26권성애 — 할 일 API (/api/daily-task) — 로그인한 회원만, 내 할 일만
//   @PathVariable 이름은 직접 적음 (VS Code 실행은 -parameters 없이 컴파일)
@RestController
@RequestMapping("/api/daily-task")
@RequiredArgsConstructor
public class DailyTaskController {

    private final DailyTaskService dailyTaskService;

    // POST — 09 할 일 추가 → 201 + {"taskId": 새 번호}
    @PostMapping
    public ResponseEntity<Map<String, Long>> createTask(
            @AuthenticationPrincipal MemberPrincipal principal,
            @Valid @RequestBody DailyTaskCreateRequest request) {
        Long taskId = dailyTaskService.createTask(principal.getMemberId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("taskId", taskId));
    }

    // PATCH /{taskId}/done — 체크 · 체크 해제 (오늘 할 일만) → 204
    @PatchMapping("/{taskId}/done")
    public ResponseEntity<Void> changeTaskDone(
            @AuthenticationPrincipal MemberPrincipal principal,
            @PathVariable("taskId") Long taskId,
            @Valid @RequestBody DailyTaskDoneRequest request) {
        dailyTaskService.changeTaskDone(principal.getMemberId(), taskId, request.done());
        return ResponseEntity.noContent().build();
    }

    // DELETE /{taskId} — 할 일 삭제 (지난 날 제외) → 204
    // [추가]2026.12.26권성애 실제로는 소프트 삭제 (deleted_at), 주소 · 응답은 그대로
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(
            @AuthenticationPrincipal MemberPrincipal principal,
            @PathVariable("taskId") Long taskId) {
        dailyTaskService.deleteTask(principal.getMemberId(), taskId);
        return ResponseEntity.noContent().build();
    }

    // [추가]2026.12.26권성애 POST /{taskId}/restore — 지운 할 일 되돌리기 (30일 안, 내 것만) → 204
    @PostMapping("/{taskId}/restore")
    public ResponseEntity<Void> restoreTask(
            @AuthenticationPrincipal MemberPrincipal principal,
            @PathVariable("taskId") Long taskId) {
        dailyTaskService.restoreTask(principal.getMemberId(), taskId);
        return ResponseEntity.noContent().build();
    }
}
