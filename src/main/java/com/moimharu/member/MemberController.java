package com.moimharu.member;

import com.moimharu.member.dto.MemberResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// [추가]2026.12.24권성애 — 회원 API (/api/member)
//   로그인 · 로그아웃 주소는 SecurityConfig 가 처리 (/oauth2/authorization/kakao, /api/logout)
@RestController
@RequestMapping("/api/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    // GET /api/member/me — 로그인한 내 정보
    //   로그인 안 했으면 SecurityConfig 가 401 을 돌려줌 → 리액트가 01 로그인 화면을 보여 줌
    @GetMapping("/me")
    public MemberResponse getMember(@AuthenticationPrincipal MemberPrincipal principal) {
        return memberService.getMember(principal.getMemberId());
    }
}
