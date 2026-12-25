package com.moimharu.member;

import java.util.Map;

import com.moimharu.member.entity.LoginProvider;
import com.moimharu.member.entity.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

// [추가]2026.12.25권성애 — KakaoOAuth2UserService → SocialOAuth2UserService (카카오 · 구글 · 네이버 공통)
//   소셜 로그인 성공 직후 스프링 시큐리티가 부르는 클래스
//   흐름: code → 토큰(스프링이 자동) → 여기서 사용자 정보를 받아 회원 찾기 · 가입 → 세션에 MemberPrincipal
//   곳마다 응답 모양이 달라서 회원 번호 · 닉네임을 꺼내는 부분만 나눔
@Service
@RequiredArgsConstructor
public class SocialOAuth2UserService extends DefaultOAuth2UserService {

    private final MemberService memberService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // 부모가 각 곳의 user-info-uri 를 불러 JSON 을 Map 으로 받아 줌
        OAuth2User socialUser = super.loadUser(userRequest);
        Map<String, Object> attributes = socialUser.getAttributes();

        // application.yml 의 registration 이름: kakao · google · naver → KAKAO · GOOGLE · NAVER
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        LoginProvider provider = LoginProvider.valueOf(registrationId.toUpperCase());

        String providerId;
        String nickname;
        switch (provider) {
            case KAKAO -> {
                // {"id":1234567890, "kakao_account":{"profile":{"nickname":"성애"}}, "properties":{"nickname":"성애"}}
                providerId = String.valueOf(attributes.get("id"));
                nickname = kakaoNickname(attributes);
            }
            case GOOGLE -> {
                // {"sub":"1048…", "name":"권성애", …} (scope: profile)
                providerId = String.valueOf(attributes.get("sub"));
                nickname = text(attributes.get("name"));
            }
            case NAVER -> {
                // {"resultcode":"00", "message":"success", "response":{"id":"Ab3x…", "nickname":"성애"}}
                Map<?, ?> response = (Map<?, ?>) attributes.get("response");
                providerId = String.valueOf(response.get("id"));
                nickname = text(response.get("nickname"));
            }
            default -> throw new OAuth2AuthenticationException("지원하지 않는 로그인: " + registrationId);
        }

        // 회원 찾기 · 없으면 가입 → 세션에 넣을 로그인 정보
        Member member = memberService.findOrCreateBySocial(provider, providerId, nickname);
        return new MemberPrincipal(member.getMemberId(), member.getNickname());
    }

    // 카카오 닉네임: kakao_account.profile.nickname → 없으면 properties.nickname
    private String kakaoNickname(Map<String, Object> attributes) {
        if (attributes.get("kakao_account") instanceof Map<?, ?> account
                && account.get("profile") instanceof Map<?, ?> profile) {
            String nickname = text(profile.get("nickname"));
            if (!nickname.equals("회원")) {
                return nickname;
            }
        }
        if (attributes.get("properties") instanceof Map<?, ?> properties) {
            return text(properties.get("nickname"));
        }
        return "회원";
    }

    // 글자가 비어 있으면 "회원", 닉네임 칸(50자)보다 길면 자름
    private String text(Object value) {
        if (value instanceof String s && !s.isBlank()) {
            return s.length() > 50 ? s.substring(0, 50) : s;
        }
        return "회원";
    }
}
