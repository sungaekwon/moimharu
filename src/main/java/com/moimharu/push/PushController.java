package com.moimharu.push;

import java.util.Map;

import com.moimharu.push.dto.PushSubscriptionRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// [추가]2026.12.16권성애 — 웹 푸시 API (/api/push)
@RestController
@RequestMapping("/api/push")
@RequiredArgsConstructor
public class PushController {

    private final PushSubscriptionService pushSubscriptionService;

    @Value("${push.vapid.public-key}")
    private String publicKey;

    // GET /api/push/public-key — 브라우저가 구독할 때 필요한 VAPID 공개키
    @GetMapping("/public-key")
    public Map<String, String> getPublicKey() {
        return Map.of("publicKey", publicKey);
    }

    // POST /api/push/subscription — 02 화면, 구독 정보 저장
    @PostMapping("/subscription")
    public ResponseEntity<Map<String, String>> saveSubscription(
            @Valid @RequestBody PushSubscriptionRequest request,
            @RequestHeader(value = "User-Agent", required = false) String userAgent) {
        pushSubscriptionService.saveSubscription(request, userAgent);
        return ResponseEntity.ok(Map.of("result", "saved"));
    }

    // DELETE /api/push/subscription?endpoint=... — 이 기기 구독 해제
    @DeleteMapping("/subscription")
    public ResponseEntity<Map<String, String>> deleteSubscription(@RequestParam String endpoint) {
        pushSubscriptionService.deleteSubscription(endpoint);
        return ResponseEntity.ok(Map.of("result", "deleted"));
    }

    // ★ 임시 API: POST /api/push/test — 저장된 구독 전부에 테스트 알림 (기능 개발이 끝나면 삭제)
    @PostMapping("/test")
    public Map<String, Integer> sendTestPush() {
        int successCount = pushSubscriptionService.sendTestPush();
        return Map.of("successCount", successCount);
    }
}
