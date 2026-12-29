package com.moimharu.global.config;

import com.moimharu.member.MemberPrincipal;
import com.moimharu.member.MemberRepository;
import com.moimharu.member.SocialOAuth2UserService;
import com.moimharu.member.entity.MemberRole;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

// [추가]2026.12.16권성애 — 보안 설정
// [추가]2026.12.24권성애 — 카카오 로그인(OAuth2) + 세션으로 변경 (임시 "전부 허용" 끝)
//   /api/**            : 로그인 필요 (안 했으면 401)
//   /api/push/public-key : 로그인 없이 허용 (배포 확인 curl 이 이 주소를 부름)
// [추가]2026.12.25권성애 GET /api/invite/{코드} : 로그인 없이 허용 (초대 링크를 받은 사람이 먼저 모임을 봄)
//   그 밖의 주소        : 허용 (리액트 화면 · 정적 파일 · 카카오 로그인 주소)
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    // [추가]2026.12.25권성애 KakaoOAuth2UserService → SocialOAuth2UserService (카카오 · 구글 · 네이버)
    private final SocialOAuth2UserService socialOAuth2UserService;
    // [추가]2026.12.29권성애 20번 운영자 확인용
    private final MemberRepository memberRepository;

    // [추가]2026.12.24권성애 로그인 뒤 돌아갈 화면 주소
    //   내 PC = http://localhost:5173/ (리액트 개발 서버) / 서버 = / (application-local.yml 에만 적고, 없으면 /)
    @Value("${login.success-url:/}")
    private String loginSuccessUrl;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // CSRF 토큰은 끔 — 대신 세션 쿠키를 SameSite=Lax 로 둬서 다른 사이트의 POST 에는 쿠키가 안 붙게 함
            //   (application.yml 의 server.servlet.session.cookie.same-site) 사용자가 늘면 CSRF 토큰 방식을 다시 검토
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth
                // 배포 확인용 · 구독 전에 필요한 공개키는 누구나
                .requestMatchers("/api/push/public-key").permitAll()
                // [추가]2026.12.25권성애 06-2 초대 화면 정보는 로그인 전에도 (GET 만, 가입 POST 는 로그인 필요)
                .requestMatchers(HttpMethod.GET, "/api/invite/*").permitAll()
                // [추가]2026.12.29권성애 20번 운영 탭 API 는 운영자(member.role = ADMIN)만 — 아니면 403
                //   세션에 든 로그인 정보(MemberPrincipal)는 바꾸지 않고 요청마다 DB 의 role 을 봄
                //   → 배포 뒤 다시 로그인할 필요 없음 · DB 에서 ADMIN 으로 바꾸면 바로 적용
                .requestMatchers("/api/admin/**").access((authentication, context) -> new AuthorizationDecision(isAdmin(authentication.get())))
                // 나머지 API 는 로그인한 사람만
                .requestMatchers("/api/**").authenticated()
                // 리액트 화면 · 정적 파일 · 카카오 로그인 시작/돌아오는 주소
                .anyRequest().permitAll())

            // 카카오 로그인
            //   시작   : /oauth2/authorization/kakao (스프링 시큐리티가 만들어 줌)
            //   돌아옴 : /login/oauth2/code/kakao   (카카오 콘솔 Redirect URI 와 같아야 함)
            .oauth2Login(oauth -> oauth
                // 소셜 사용자 정보를 받으면 우리 회원으로 바꾸는 클래스
                //   시작 주소: /oauth2/authorization/kakao · /google · /naver (등록 이름만 다름)
                .userInfoEndpoint(info -> info.userService(socialOAuth2UserService))
                // 성공하면 홈으로 — 리액트가 /api/member/me 로 내 정보를 다시 불러옴
                .defaultSuccessUrl(loginSuccessUrl, true)
                // 실패하면 홈으로 + 표시 (리액트가 안내 문구를 띄움)
                .failureUrl(loginSuccessUrl + "?loginError=1"))

            // 로그인 안 한 상태로 API 를 부르면 카카오로 보내지 말고 401 만 돌려줌 (리액트가 판단)
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))

            // 로그아웃: POST /api/logout → 세션 삭제 · 쿠키 삭제 → 204 (내용 없음)
            .logout(logout -> logout
                .logoutUrl("/api/logout")
                // [추가]2026.12.25권성애 MySQL 세션(spring-session-jdbc)은 쿠키 이름이 SESSION (JSESSIONID → SESSION)
                .deleteCookies("SESSION")
                .logoutSuccessHandler((req, resp, authentication) -> resp.setStatus(HttpServletResponse.SC_NO_CONTENT)));

        return http.build();
    }

    // [추가]2026.12.29권성애 20번 로그인했고 + DB 에서 그 회원의 role 이 ADMIN 인지 (운영 탭 요청 때만 한 번 조회)
    private boolean isAdmin(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof MemberPrincipal principal)) {
            return false;
        }
        return memberRepository.findById(principal.getMemberId())
                .map(member -> member.getRole() == MemberRole.ADMIN)
                .orElse(false);
    }
}
