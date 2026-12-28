package com.moimharu.club;

import java.util.List;
import java.util.Map;

import com.moimharu.club.dto.ClubAlarmRequest;
import com.moimharu.club.dto.ClubCreateRequest;
import com.moimharu.club.dto.ClubDetailResponse;
import com.moimharu.club.dto.ClubSummaryResponse;
import com.moimharu.club.entity.ClubType;
import com.moimharu.member.MemberPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// [추가]2026.12.25권성애 — 모임 API (/api/club) — 로그인한 회원만 (SecurityConfig /api/**)
@RestController
@RequestMapping("/api/club")
@RequiredArgsConstructor
public class ClubController {

    private final ClubService clubService;

    // GET /api/club?type=WORKOUT — 04 내 모임 목록 (type 을 빼면 전체)
    @GetMapping
    public List<ClubSummaryResponse> getClubList(
            @AuthenticationPrincipal MemberPrincipal principal,
            // [추가]2026.12.25권성애 이름("type")을 직접 적음 — VS Code 실행은 -parameters 없이 컴파일돼서 변수 이름을 못 읽음
            @RequestParam(name = "type", required = false) ClubType type) {
        return clubService.getClubList(principal.getMemberId(), type);
    }

    // POST /api/club — 05 모임 만들기 → 201 + {"clubId": 새 번호}
    @PostMapping
    public ResponseEntity<Map<String, Long>> createClub(
            @AuthenticationPrincipal MemberPrincipal principal,
            @Valid @RequestBody ClubCreateRequest request) {
        Long clubId = clubService.createClub(principal.getMemberId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("clubId", clubId));
    }

    // GET /api/club/{clubId} — 07 모임 상세 (멤버만)
    @GetMapping("/{clubId}")
    public ClubDetailResponse getClubDetail(
            @AuthenticationPrincipal MemberPrincipal principal,
            // [추가]2026.12.25권성애 이름("clubId")을 직접 적음 (위와 같은 이유)
            @PathVariable("clubId") Long clubId) {
        return clubService.getClubDetail(principal.getMemberId(), clubId);
    }

    // [추가]2026.12.25권성애 POST /api/club/{clubId}/invite-code — 06-1 초대 링크 다시 만들기 (모임장만)
    //   → {"inviteCode": "새 코드"}
    @PostMapping("/{clubId}/invite-code")
    public Map<String, String> renewInviteCode(
            @AuthenticationPrincipal MemberPrincipal principal,
            @PathVariable("clubId") Long clubId) {
        return Map.of("inviteCode", clubService.renewInviteCode(principal.getMemberId(), clubId));
    }

    // [추가]2026.12.26권성애 PATCH /api/club/{clubId}/alarm — 이 모임 알림 켜기 · 끄기 (내 것만) → 204
    //   예) {"alarmOn": false}
    @PatchMapping("/{clubId}/alarm")
    public ResponseEntity<Void> changeClubAlarm(
            @AuthenticationPrincipal MemberPrincipal principal,
            @PathVariable("clubId") Long clubId,
            @Valid @RequestBody ClubAlarmRequest request) {
        clubService.changeClubAlarm(principal.getMemberId(), clubId, request.alarmOn());
        return ResponseEntity.noContent().build();
    }

    // [추가]2026.12.28권성애 19번 DELETE /api/club/{clubId}/member — 모임 나가기 (나 자신만) → 204
    //   400 모임장 / 404 모임 없음 · 이미 멤버 아님
    @DeleteMapping("/{clubId}/member")
    public ResponseEntity<Void> leaveClub(
            @AuthenticationPrincipal MemberPrincipal principal,
            @PathVariable("clubId") Long clubId) {
        clubService.leaveClub(principal.getMemberId(), clubId);
        return ResponseEntity.noContent().build();
    }
}
