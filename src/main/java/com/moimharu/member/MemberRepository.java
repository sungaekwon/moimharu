package com.moimharu.member;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.moimharu.member.entity.Member;
import com.moimharu.member.entity.MemberRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// [추가]2026.12.24권성애 — member 테이블 조회
// [추가]2026.12.25권성애 findByKakaoId 삭제 → 로그인 방법으로 찾기는 MemberLoginRepository.findByProviderAndProviderId
public interface MemberRepository extends JpaRepository<Member, Long> {

    // [추가]2026.12.27권성애 14번 돌아보기 알림 받을 사람
    //   돌아보기 알림 켬 + 고른 시각이 지금 + 그날 돌아보기를 안 씀 + 알림 받을 기기가 하나 이상 있음
    //   (기기가 없는 사람까지 고르면 매일 밤 "기기 없음" 실패 기록만 쌓여서 뺌)
    @Query("""
            SELECT m FROM Member m
            WHERE m.reviewAlarmOn = true
              AND m.reviewAlarmTime = :time
              AND NOT EXISTS (SELECT r FROM DailyReview r WHERE r.memberId = m.memberId AND r.reviewDate = :date)
              AND EXISTS (SELECT s FROM PushSubscription s WHERE s.memberId = m.memberId)
            """)
    List<Member> findReviewAlarmTarget(@Param("time") LocalTime time, @Param("date") LocalDate date);

    // [추가]2026.12.29권성애 20번 운영자들 (새 의견 알림 받을 사람)
    List<Member> findAllByRole(MemberRole role);
}
