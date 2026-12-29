package com.moimharu.feedback;

import java.util.List;

import com.moimharu.feedback.entity.Feedback;
import com.moimharu.feedback.entity.FeedbackStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

// [추가]2026.12.29권성애 20번 — feedback 테이블 조회
// [추가]2026.12.29권성애 20-② 목록은 Slice (한 쪽 + "다음 쪽이 있나"만) — 전체 개수 COUNT 쿼리를 안 해서 가벼움 → 화면의 [더 보기]
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    // 내가 보낸 의견 (최신순, 한 쪽씩) — idx_feedback_member
    Slice<Feedback> findAllByMemberIdOrderByCreatedAtDesc(Long memberId, Pageable pageable);

    // 내가 보낸 의견 전체 개수 ("내가 보낸 의견 12건")
    long countByMemberId(Long memberId);

    // 운영 탭: 상태 하나의 목록 (최신순, 한 쪽씩) — idx_feedback_status
    Slice<Feedback> findAllByStatusOrderByCreatedAtDesc(FeedbackStatus status, Pageable pageable);

    // 운영 탭: 상태별 개수 [상태, 개수] — 칩 "접수 2 · 확인 1 …"
    @Query("SELECT f.status, COUNT(f) FROM Feedback f GROUP BY f.status")
    List<Object[]> countGroupByStatus();
}
