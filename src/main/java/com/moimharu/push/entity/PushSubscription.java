package com.moimharu.push.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// [추가]2026.12.16권성애 — push_subscription 테이블 (기기 하나당 한 줄)
// 브라우저가 subscribe() 할 때 만든 우편함 주소(endpoint)와 암호화 키 2개를 저장
@Entity
@Table(name = "push_subscription")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)   // JPA 용 빈 생성자 (밖에서는 create 로만 만들기)
public class PushSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "push_subscription_id")
    private Long pushSubscriptionId;

    // ★ 임시로 빈칸 허용 (회원 기능 전). 카카오 로그인 단계에서 nullable = false + Member 연관관계로 바꿀 것
    @Column(name = "member_id")
    private Long memberId;

    // 브라우저 우편함 주소 (유니크: 같은 기기가 두 번 저장되지 않게)
    @Column(name = "endpoint", nullable = false, unique = true, length = 500)
    private String endpoint;

    // 브라우저 공개 자물쇠 (P-256 + Diffie-Hellman)
    @Column(name = "p256dh", nullable = false)
    private String p256dh;

    // 암호화 때 같이 섞는 비밀 값
    @Column(name = "auth", nullable = false)
    private String auth;

    // 어떤 기기 · 브라우저인지 (12 내 정보 화면, 문의 대응용)
    @Column(name = "device_info")
    private String deviceInfo;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // 새 구독 만들기
    public static PushSubscription create(String endpoint, String p256dh, String auth, String deviceInfo) {
        PushSubscription subscription = new PushSubscription();
        subscription.endpoint = endpoint;
        subscription.p256dh = p256dh;
        subscription.auth = auth;
        subscription.deviceInfo = deviceInfo;
        subscription.createdAt = LocalDateTime.now();
        return subscription;
    }

    // 같은 endpoint 로 다시 구독하면 키와 기기 정보만 바꿈
    public void changeKey(String p256dh, String auth, String deviceInfo) {
        this.p256dh = p256dh;
        this.auth = auth;
        this.deviceInfo = deviceInfo;
    }
}
