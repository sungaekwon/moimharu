package com.moimharu.feedback;

import java.util.Map;

import com.moimharu.feedback.dto.FeedbackPageResponse;
import com.moimharu.feedback.entity.Feedback;
import com.moimharu.global.file.ImageStorage;
import com.moimharu.member.MemberPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

// [추가]2026.12.29권성애 20번 — 의견 보내기 (로그인한 누구나)
//   POST /api/feedback                     — multipart (category · screen · content · image 선택) → 201 {"feedbackId": n}
//   GET  /api/feedback/me                  — 내가 보낸 의견 (최신순, 상태 · 운영자 답 포함)
//        [추가]2026.12.29권성애 20-② ?page=0&size=10 → {"items":[…],"hasNext":true,"total":12}
//   GET  /api/feedback/{feedbackId}/image  — 사진 (보낸 본인 · 운영자만, 아니면 404)
//   @RequestParam · @PathVariable 이름은 직접 적음 (VS Code 실행은 -parameters 없이 컴파일)
@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final ImageStorage imageStorage;

    @PostMapping
    public ResponseEntity<Map<String, Long>> create(
            @AuthenticationPrincipal MemberPrincipal principal,
            @RequestParam("category") String category,
            @RequestParam("screen") String screen,
            @RequestParam("content") String content,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        Long feedbackId = feedbackService.create(principal.getMemberId(), category, screen, content, image);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("feedbackId", feedbackId));
    }

    @GetMapping("/me")
    public FeedbackPageResponse findMine(
            @AuthenticationPrincipal MemberPrincipal principal,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return feedbackService.findMine(principal.getMemberId(), page, size);
    }

    // 사진은 개인 것이라 브라우저 · 중간 서버에 남기지 않음 (no-store)
    @GetMapping("/{feedbackId}/image")
    public ResponseEntity<byte[]> image(
            @AuthenticationPrincipal MemberPrincipal principal,
            @PathVariable("feedbackId") Long feedbackId) {
        Feedback feedback = feedbackService.findForImage(principal.getMemberId(), feedbackId);
        return ResponseEntity.ok()
                .contentType(imageStorage.mediaTypeOf(feedback.getImageName()))
                .cacheControl(CacheControl.noStore())
                .body(imageStorage.load(feedback.getImageName()));
    }
}
