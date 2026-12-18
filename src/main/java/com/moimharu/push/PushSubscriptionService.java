package com.moimharu.push;

import java.util.List;

import com.moimharu.push.dto.PushSubscriptionRequest;
import com.moimharu.push.entity.PushSubscription;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// [추가]2026.12.16권성애 — 푸시 구독 저장 · 삭제 · 테스트 발송
@Slf4j
@Service
@RequiredArgsConstructor
public class PushSubscriptionService {

    private final PushSubscriptionRepository pushSubscriptionRepository;
    private final PushSender pushSender;

    // endpoint 가 이미 있으면 키만 바꾸고, 없으면 새로 저장
    // (회원 기능 전이라 member_id 는 비워 둠 → 카카오 로그인 단계에서 회원 번호를 같이 저장)
    @Transactional
    public void saveSubscription(PushSubscriptionRequest request, String userAgent) {
        String deviceInfo = shorten(userAgent);
        pushSubscriptionRepository.findByEndpoint(request.endpoint())
                .ifPresentOrElse(
                        found -> found.changeKey(request.keys().p256dh(), request.keys().auth(), deviceInfo),
                        () -> pushSubscriptionRepository.save(PushSubscription.create(
                                request.endpoint(), request.keys().p256dh(), request.keys().auth(), deviceInfo)));
    }

    // endpoint 로 찾아 삭제 (없으면 아무 일도 안 함)
    @Transactional
    public void deleteSubscription(String endpoint) {
        pushSubscriptionRepository.findByEndpoint(endpoint)
                .ifPresent(pushSubscriptionRepository::delete);
    }

    // ★ 임시: 저장된 구독 전부에 테스트 알림 발송 (기능 개발이 끝나면 삭제)
    // @return 접수 성공(2xx) 건수
    @Transactional
    public int sendTestPush() {
        String payload = "{\"title\":\"moim-haru 테스트 알림\","
                + "\"body\":\"진동 알림이 오면 성공이에요\","
                + "\"url\":\"/\"}";

        List<PushSubscription> subscriptions = pushSubscriptionRepository.findAll();
        int successCount = 0;
        for (PushSubscription subscription : subscriptions) {
            int status = pushSender.send(subscription, payload);
            if (status == 404 || status == 410) {
                // 사용자가 알림을 끄거나 브라우저 데이터를 지움 → 죽은 주소라 삭제
                pushSubscriptionRepository.delete(subscription);
                log.info("만료된 구독 삭제 subscriptionId={}", subscription.getPushSubscriptionId());
            } else if (status >= 200 && status < 300) {
                successCount++;
            }
        }
        return successCount;
    }

    // User-Agent 는 길어서 컬럼(255자)에 맞게 자름
    private String shorten(String userAgent) {
        if (userAgent == null) {
            return null;
        }
        return userAgent.length() > 255 ? userAgent.substring(0, 255) : userAgent;
    }
}
