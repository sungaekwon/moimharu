package com.moimharu.club.event;

// [추가]2026.12.28권성애 19번 — "멤버가 모임을 나갔다" 이벤트 (ClubService.leaveClub 이 던짐)
//   받는 곳: NotificationEventListener.onClubLeft (파라미터 타입으로 연결) → 커밋 뒤 모임장에게 알림
//   나간 사람의 멤버 줄은 이미 지워져서, 알림 글에 쓸 닉네임을 같이 담아 둠
public record ClubLeftEvent(Long clubId, Long leaderId, Long leaverId, String leaverNickname) {
}
