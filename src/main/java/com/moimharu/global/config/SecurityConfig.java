package com.moimharu.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

// [추가]2026.12.16권성애 — 보안 설정
// ★ 임시: 웹 푸시 테스트 단계라 모든 요청을 허용한다.
//   카카오 로그인 단계에서 /api/** 는 로그인 필요, 초대 정보 · 정적 파일만 허용으로 바꿀 것
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // JSON API 라서 폼 로그인용 CSRF 토큰은 끔 (카카오 로그인 단계에서 다시 검토)
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
