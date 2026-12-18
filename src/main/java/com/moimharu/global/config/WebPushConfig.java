package com.moimharu.global.config;

import java.security.GeneralSecurityException;
import java.security.Security;

import nl.martijndwars.webpush.PushService;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// [추가]2026.12.16권성애 — 웹 푸시 설정
// VAPID 키 3개(push.vapid.*)를 읽어 PushService(web-push 라이브러리)를 하나 만들어 둔다.
//   public-key  : 브라우저가 구독할 때 등록 (GET /api/push/public-key 로 내려줌)
//   private-key : 서버가 보낼 때 서명 (local yml · 서버 .env 에만)
//   subject     : 푸시 서비스가 연락할 주소 (mailto:...)
// ★ 키가 비어 있거나 잘못되면 앱이 시작할 때 바로 오류가 난다 → application-local.yml 부터 채우기
@Configuration
public class WebPushConfig {

    @Bean
    public PushService pushService(
            @Value("${push.vapid.public-key}") String publicKey,
            @Value("${push.vapid.private-key}") String privateKey,
            @Value("${push.vapid.subject}") String subject) throws GeneralSecurityException {

        // 메시지 암호화(p256dh · auth)에 쓰는 암호 라이브러리를 자바에 등록 (한 번만)
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
        return new PushService(publicKey, privateKey, subject);
    }
}
