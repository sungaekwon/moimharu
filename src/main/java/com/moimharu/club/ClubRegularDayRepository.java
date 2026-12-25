package com.moimharu.club;

import java.util.List;

import com.moimharu.club.entity.ClubRegularDay;
import org.springframework.data.jpa.repository.JpaRepository;

// [추가]2026.12.25권성애 — club_regular_day 읽기 · 쓰기
public interface ClubRegularDayRepository extends JpaRepository<ClubRegularDay, Long> {

    // 모임의 정기 요일 목록
    List<ClubRegularDay> findAllByClubId(Long clubId);
}
