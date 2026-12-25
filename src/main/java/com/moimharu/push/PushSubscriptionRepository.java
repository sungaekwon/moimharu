package com.moimharu.push;

import java.util.List;
import java.util.Optional;

import com.moimharu.push.entity.PushSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

// [추가]2026.12.16권성애 — push_subscription 읽기 · 쓰기
public interface PushSubscriptionRepository extends JpaRepository<PushSubscription, Long> {

    // endpoint 로 구독 찾기 (다시 구독 · 구독 해제 때)
    Optional<PushSubscription> findByEndpoint(String endpoint);

    // [추가]2026.12.25권성애 한 회원의 구독(기기) 전부 — 테스트 발송, 나중에 참석 · 새 일정 알림(11번)에서 씀
    List<PushSubscription> findAllByMemberId(Long memberId);
}
