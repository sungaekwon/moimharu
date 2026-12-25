package com.moimharu.club.entity;

// [추가]2026.12.25권성애 — 모임 안에서의 역할
public enum ClubRole {
    // 모임장 (모임을 만든 사람, 모임마다 1명)
    LEADER,
    // 일반 멤버 (초대 링크로 들어온 사람 — 9번)
    MEMBER
}
