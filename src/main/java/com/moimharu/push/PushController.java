package com.moimharu.push;

import java.util.Map;

import com.moimharu.member.MemberPrincipal;
import com.moimharu.push.dto.PushSubscriptionRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    // [추가]2026.12.25권성애 로그인한 회원(principal)의 기기로 저장
    @PostMapping("/subscription")
    public ResponseEntity<Map<String, String>> saveSubscription(
            @AuthenticationPrincipal MemberPrincipal principal,
            @Valid @RequestBody PushSubscriptionRequest request,
            @RequestHeader(value = "User-Agent", required = false) String userAgent) {
        pushSubscriptionService.saveSubscription(principal.getMemberId(), request, userAgent);
        return ResponseEntity.ok(Map.of("result", "saved"));
    }

    // DELETE /api/push/subscription?endpoint=... — 이 기기 구독 해제
    // [추가]2026.12.25권성애 내 구독만 지움
    @DeleteMapping("/subscription")
    public ResponseEntity<Map<String, String>> deleteSubscription(
            @AuthenticationPrincipal MemberPrincipal principal,
            // [추가]2026.12.25권성애 이름("endpoint")을 직접 적음 — -parameters 없이 컴파일돼도 동작
            @RequestParam("endpoint") String endpoint) {
        pushSubscriptionService.deleteSubscription(principal.getMemberId(), endpoint);
        return ResponseEntity.ok(Map.of("result", "deleted"));
    }

    // POST /api/push/test — 시험 알림 보내기 (내 기기 모두에, 1분에 한 번 — 다시 누르면 429)
    // [추가]2026.12.27권성애 16번 임시 API → 정식 기능으로 남김 (주소 · 응답은 그대로)
    // [추가]2026.12.25권성애 저장된 구독 전부 → 로그인한 회원의 기기에만
    @PostMapping("/test")
    public Map<String, Integer> sendTestPush(@AuthenticationPrincipal MemberPrincipal principal) {
        int successCount = pushSubscriptionService.sendTestPush(principal.getMemberId());
        return Map.of("successCount", successCount);
    }
}
