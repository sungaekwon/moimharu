package com.moimharu.push;

import com.moimharu.push.entity.PushSubscription;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.PushService;
import nl.martijndwars.webpush.Urgency;
import org.apache.http.HttpResponse;
import org.springframework.stereotype.Component;

// [추가]2026.12.16권성애 — 바깥 푸시 서버(구글 FCM · 애플 등)와 통신만 하는 부품
// 컨트롤러도 서비스도 아닌 @Component. "누구에게 보낼지 · 실패하면 어떻게 할지" 판단은 서비스가 한다.
@Slf4j
@Component
@RequiredArgsConstructor
public class PushSender {

    private final PushService pushService;

    /**
     * 웹 푸시 한 건 발송
     * @return 푸시 서버의 HTTP 상태 코드 (201 = 접수 성공, 404 · 410 = 구독 만료), 연결 자체가 실패하면 -1
     * [추가]2026.12.28권성애 ttlSeconds = 푸시 서버가 알림을 보관하는 최대 시간(초)
     *   기기가 잠들어 있으면 푸시 서버(FCM 등)가 보관했다가 깨어날 때 전달 → 이 시간이 지나면 버림
     *   (지정하지 않으면 라이브러리 기본 28일 → 어젯밤 22시 돌아보기 알림이 다음 날 아침 8:32에 온 원인)
     */
    public int send(PushSubscription subscription, String payload, int ttlSeconds) {
        try {
            // endpoint + 브라우저 키 2개로 payload 를 암호화한 알림 만들기
            // [추가]2026.12.28권성애 생성자 → builder 로 바꾸고 ttl · urgency 추가
            //   urgency HIGH = "급함" 표시 → 안드로이드가 잠든 브라우저를 깨워 바로 전달할 가능성이 높아짐
            Notification notification = Notification.builder()
                    .endpoint(subscription.getEndpoint())
                    .userPublicKey(subscription.getP256dh())
                    .userAuth(subscription.getAuth())
                    .payload(payload)
                    .ttl(ttlSeconds)
                    .urgency(Urgency.HIGH)
                    .build();
            // VAPID 개인키로 서명해서 푸시 서버로 POST
            HttpResponse response = pushService.send(notification);
            int status = response.getStatusLine().getStatusCode();
            log.info("푸시 발송 결과 status={} subscriptionId={}", status, subscription.getPushSubscriptionId());
            return status;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("푸시 발송 중단 subscriptionId={}", subscription.getPushSubscriptionId(), e);
            return -1;
        } catch (Exception e) {
            log.warn("푸시 발송 실패 subscriptionId={}", subscription.getPushSubscriptionId(), e);
            return -1;
        }
    }
}
