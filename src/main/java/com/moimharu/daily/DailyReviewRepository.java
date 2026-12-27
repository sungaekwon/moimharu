package com.moimharu.daily;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.moimharu.daily.entity.DailyReview;
import org.springframework.data.jpa.repository.JpaRepository;

// [추가]2026.12.27권성애 — daily_review 읽기 · 쓰기
public interface DailyReviewRepository extends JpaRepository<DailyReview, Long> {

    // 그날 내 돌아보기 (없으면 아직 안 씀)
    Optional<DailyReview> findByMemberIdAndReviewDate(Long memberId, LocalDate reviewDate);

    // 기록 — 한 달 내 돌아보기 (달력 표시 · 쓴 날 수)
    List<DailyReview> findAllByMemberIdAndReviewDateBetween(Long memberId, LocalDate start, LocalDate end);
}
