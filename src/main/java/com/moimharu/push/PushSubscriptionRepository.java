package com.moimharu.push;

import java.util.Optional;

import com.moimharu.push.entity.PushSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

// [추가]2026.12.16권성애 — push_subscription 읽기 · 쓰기
public interface PushSubscriptionRepository extends JpaRepository<PushSubscription, Long> {

    // endpoint 로 구독 찾기 (다시 구독 · 구독 해제 때)
    Optional<PushSubscription> findByEndpoint(String endpoint);
}
