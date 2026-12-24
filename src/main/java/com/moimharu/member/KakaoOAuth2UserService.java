package com.moimharu.member;

import java.util.Map;

import com.moimharu.member.entity.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

// [추가]2026.12.24권성애 — 카카오 로그인 성공 직후 스프링 시큐리티가 부르는 클래스
//   흐름: 카카오가 code 를 돌려줌 → 스프링이 code 로 토큰을 받음 → 여기서 사용자 정보를 받아 회원 저장
//   loadUser 는 스프링이 정한 이름이라 바꿀 수 없음
@Service
@RequiredArgsConstructor
public class KakaoOAuth2UserService extends DefaultOAuth2UserService {

    private final MemberService memberService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // 부모(DefaultOAuth2UserService)가 카카오 user-info-uri(/v2/user/me)를 불러 JSON 을 Map 으로 받아 줌
        //   예) {"id":1234567890, "kakao_account":{"profile":{"nickname":"성애"}}, "properties":{"nickname":"성애"}}
        OAuth2User kakaoUser = super.loadUser(userRequest);
        Map<String, Object> attributes = kakaoUser.getAttributes();

        // 카카오 회원 번호 (숫자)
        Long kakaoId = ((Number) attributes.get("id")).longValue();

        // 닉네임: kakao_account.profile.nickname → 없으면 properties.nickname → 그래도 없으면 "회원"
        String nickname = extractNickname(attributes);

        // 회원 찾기 · 없으면 가입 → 세션에 넣을 로그인 정보로 바꿈
        Member member = memberService.findOrCreateByKakao(kakaoId, nickname);
        return new MemberPrincipal(member.getMemberId(), member.getNickname());
    }

    // 카카오 응답에서 닉네임 꺼내기 (응답 모양이 동의 항목에 따라 조금씩 달라서 두 곳을 봄)
    private String extractNickname(Map<String, Object> attributes) {
        Object account = attributes.get("kakao_account");
        if (account instanceof Map<?, ?> accountMap && accountMap.get("profile") instanceof Map<?, ?> profile
                && profile.get("nickname") instanceof String nickname && !nickname.isBlank()) {
            return nickname;
        }
        Object properties = attributes.get("properties");
        if (properties instanceof Map<?, ?> propertyMap && propertyMap.get("nickname") instanceof String nickname
                && !nickname.isBlank()) {
            return nickname;
        }
        return "회원";
    }
}
