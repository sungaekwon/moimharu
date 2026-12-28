package com.moimharu.push;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.moimharu.push.dto.PushSubscriptionRequest;
import com.moimharu.push.entity.PushSubscription;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// [추가]2026.12.16권성애 — 푸시 구독 저장 · 삭제 · 테스트 발송
// [추가]2026.12.27권성애 16번 테스트 발송(임시) → 정식 기능 "시험 알림 보내기" (1분에 한 번)
@Slf4j
@Service
@RequiredArgsConstructor
public class PushSubscriptionService {

    private final PushSubscriptionRepository pushSubscriptionRepository;
    private final PushSender pushSender;

    // [추가]2026.12.27권성애 회원 번호 → 마지막으로 시험 알림을 보낸 시각 (1분에 한 번 막기)
    //   서버 메모리에만 둠 → 앱을 다시 시작하면 잊지만 1분짜리라 괜찮음 (서버 1대 기준)
    //   ConcurrentHashMap = 여러 요청 스레드가 동시에 읽고 써도 안전한 Map
    private final Map<Long, LocalDateTime> lastTestPushAt = new ConcurrentHashMap<>();

    // [추가]2026.12.28권성애 시험 알림 보관 시간 10분 — 기기가 꺼져 있다가 다음 날 시험 알림이 오면 헷갈려서
    private static final int TEST_TTL_SECONDS = 600;

    // endpoint 가 이미 있으면 키만 바꾸고, 없으면 새로 저장
    // [추가]2026.12.25권성애 로그인한 회원 번호(memberId)를 같이 저장 (임시 빈칸 끝)
    @Transactional
    public void saveSubscription(Long memberId, PushSubscriptionRequest request, String userAgent) {
        String deviceInfo = shorten(userAgent);
        pushSubscriptionRepository.findByEndpoint(request.endpoint())
                .ifPresentOrElse(
                        found -> found.changeKey(memberId, request.keys().p256dh(), request.keys().auth(), deviceInfo),
                        () -> pushSubscriptionRepository.save(PushSubscription.create(
                                memberId, request.endpoint(), request.keys().p256dh(), request.keys().auth(), deviceInfo)));
    }

    // endpoint 로 찾아 삭제 (없으면 아무 일도 안 함)
    // [추가]2026.12.25권성애 내 구독일 때만 삭제 (남의 endpoint 를 알아도 지울 수 없게)
    @Transactional
    public void deleteSubscription(Long memberId, String endpoint) {
        pushSubscriptionRepository.findByEndpoint(endpoint)
                .filter(found -> found.getMemberId().equals(memberId))
                .ifPresent(pushSubscriptionRepository::delete);
    }

    // 시험 알림 보내기 — 내 기기 모두에 (내 정보 → 이 기기 알림 → 펼치기 → [시험 알림 보내기])
    // [추가]2026.12.25권성애 저장된 구독 전부 → 로그인한 회원의 기기에만
    // [추가]2026.12.27권성애 16번 정식 기능: 1분 안에 다시 누르면 429, 알림 글을 [모임하루] 모양으로, 누르면 내 정보(/me)
    // @return 접수 성공(2xx) 건수
    @Transactional
    public int sendTestPush(Long memberId) {
        // [추가]2026.12.27권성애 1분에 한 번 — 마지막 보낸 시각 + 1분이 아직 안 지났으면 429
        LocalDateTime last = lastTestPushAt.get(memberId);
        if (last != null && last.plusMinutes(1).isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "시험 알림은 1분에 한 번 보낼 수 있어요");
        }
        lastTestPushAt.put(memberId, LocalDateTime.now());

        // [추가]2026.12.27권성애 글 바꿈 (다른 알림과 같은 [모임하루] 모양, PC 는 진동이 없어 '진동' 뺌)
        String payload = "{\"title\":\"[모임하루] 시험 알림\","
                + "\"body\":\"이 기기에서 알림을 잘 받고 있어요\","
                + "\"url\":\"/me\"}";

        // [추가]2026.12.25권성애 findAll() → findAllByMemberId(memberId)
        List<PushSubscription> subscriptions = pushSubscriptionRepository.findAllByMemberId(memberId);
        int successCount = 0;
        for (PushSubscription subscription : subscriptions) {
            // [추가]2026.12.28권성애 보관 시간 같이 넘김
            int status = pushSender.send(subscription, payload, TEST_TTL_SECONDS);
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
