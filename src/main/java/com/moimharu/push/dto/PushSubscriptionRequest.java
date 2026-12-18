package com.moimharu.push.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// [추가]2026.12.16권성애 — 구독 저장 요청 (POST /api/push/subscription)
// 브라우저 subscription.toJSON() 모양 그대로:
//   { "endpoint": "https://fcm.googleapis.com/...", "keys": { "p256dh": "...", "auth": "..." } }
public record PushSubscriptionRequest(
        @NotBlank String endpoint,
        @NotNull @Valid Keys keys) {

    public record Keys(
            @NotBlank String p256dh,
            @NotBlank String auth) {
    }
}
