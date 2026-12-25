package com.moimharu.club;

import java.util.Map;

import com.moimharu.club.dto.InviteInfoResponse;
import com.moimharu.member.MemberPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// [추가]2026.12.25권성애 — 초대 링크 API (/api/invite)
//   GET 은 로그인 없이 (SecurityConfig), POST 가입은 로그인 필요
@RestController
@RequestMapping("/api/invite")
@RequiredArgsConstructor
public class InviteController {

    private final InviteService inviteService;

    // GET /api/invite/{inviteCode} — 06-2 초대 화면 정보 (코드가 틀리면 404)
    @GetMapping("/{inviteCode}")
    public InviteInfoResponse getInviteInfo(@PathVariable("inviteCode") String inviteCode) {
        return inviteService.getInviteInfo(inviteCode);
    }

    // POST /api/invite/{inviteCode}/join — 가입 → {"clubId": n, "alreadyJoined": false}
    @PostMapping("/{inviteCode}/join")
    public Map<String, Object> joinClub(
            @AuthenticationPrincipal MemberPrincipal principal,
            @PathVariable("inviteCode") String inviteCode) {
        return inviteService.joinClub(principal.getMemberId(), inviteCode);
    }
}
