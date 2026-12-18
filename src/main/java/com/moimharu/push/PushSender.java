package com.moimharu.push;

import com.moimharu.push.entity.PushSubscription;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.PushService;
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
     */
    public int send(PushSubscription subscription, String payload) {
        try {
            // endpoint + 브라우저 키 2개로 payload 를 암호화한 알림 만들기
            Notification notification = new Notification(
                    subscription.getEndpoint(),
                    subscription.getP256dh(),
                    subscription.getAuth(),
                    payload);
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
