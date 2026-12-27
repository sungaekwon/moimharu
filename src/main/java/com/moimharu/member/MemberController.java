package com.moimharu.member;

import com.moimharu.member.dto.MemberAlarmRequest;
import com.moimharu.member.dto.MemberResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    // [추가]2026.12.27권성애 PATCH /api/member/me/alarm — 화면 12 내 정보의 알림 설정 저장 → 204
    @PatchMapping("/me/alarm")
    public ResponseEntity<Void> changeAlarm(
            @AuthenticationPrincipal MemberPrincipal principal,
            @Valid @RequestBody MemberAlarmRequest request) {
        memberService.changeAlarm(principal.getMemberId(), request);
        return ResponseEntity.noContent().build();
    }
}
