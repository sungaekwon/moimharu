package com.moimharu.feedback;

import java.util.Map;

import com.moimharu.feedback.dto.FeedbackResponse;
import com.moimharu.feedback.dto.FeedbackUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// [추가]2026.12.29권성애 20번 — 운영 탭 피드백 (운영자만 — SecurityConfig 가 /api/admin/** 를 ADMIN 만 통과시킴)
//   GET   /api/admin/feedback?status=RECEIVED&page=0&size=20 — 그 상태의 한 쪽 + 상태별 개수 + hasNext
//   [추가]2026.12.29권성애 20-②
//   GET   /api/admin/feedback/{feedbackId}  — 자세히 (닉네임 포함)
//   PATCH /api/admin/feedback/{feedbackId}  — 상태 · 답 저장 → 204
@RestController
@RequestMapping("/api/admin/feedback")
@RequiredArgsConstructor
public class AdminFeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping
    public Map<String, Object> list(
            @RequestParam(value = "status", defaultValue = "RECEIVED") String status,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        return feedbackService.findForAdmin(status, page, size);
    }

    @GetMapping("/{feedbackId}")
    public FeedbackResponse detail(@PathVariable("feedbackId") Long feedbackId) {
        return feedbackService.findDetail(feedbackId);
    }

    @PatchMapping("/{feedbackId}")
    public ResponseEntity<Void> update(
            @PathVariable("feedbackId") Long feedbackId,
            @Valid @RequestBody FeedbackUpdateRequest request) {
        feedbackService.update(feedbackId, request);
        return ResponseEntity.noContent().build();
    }
}
