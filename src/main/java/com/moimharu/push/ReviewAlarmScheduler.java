package com.moimharu.push;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import com.moimharu.daily.DailyTaskRepository;
import com.moimharu.daily.entity.DailyTask;
import com.moimharu.member.MemberRepository;
import com.moimharu.member.entity.Member;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// [추가]2026.12.27권성애 — 14번 돌아보기 알림 (오후 8 · 9 · 10 · 11시 정각)
//   그 시각을 고른 사람 중 오늘 돌아보기를 안 쓴 사람에게만, 하루 한 번
//   같은 날 두 번 막기 = notification_log 유니크 (member_id, REVIEW_REMINDER, "2026-12-27")
//     → 앱을 다시 시작해서 같은 시각에 한 번 더 돌아도 이미 보낸 사람은 건너뜀
@Slf4j
@Component
@RequiredArgsConstructor
public class ReviewAlarmScheduler {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final MemberRepository memberRepository;
    private final DailyTaskRepository dailyTaskRepository;
    private final NotificationService notificationService;

    // 초 분 시 일 월 요일 — 20 ~ 23시의 0분 0초 (서버 시간대와 상관없이 한국 시각)
    @Scheduled(cron = "0 0 20-23 * * *", zone = "Asia/Seoul")
    //@Scheduled(cron = "0 45 16 * * *", zone = "Asia/Seoul")
    public void sendReviewAlarm() {
        LocalDate today = LocalDate.now(SEOUL);
        // 지금 시각을 정각으로 (예: 22:00:00.012 → 22:00) — 저장된 값과 비교
        LocalTime time = LocalTime.of(LocalTime.now(SEOUL).getHour(), 0);

        List<Member> targets = memberRepository.findReviewAlarmTarget(time, today);
        log.info("돌아보기 알림 {} 대상 {}명", time, targets.size());

        for (Member member : targets) {
            try {
                List<DailyTask> tasks = dailyTaskRepository.findAllByMemberIdAndTaskDate(member.getMemberId(), today);
                int doneCount = (int) tasks.stream().filter(DailyTask::isDone).count();
                notificationService.notifyReview(member.getMemberId(), today, doneCount, tasks.size());
            } catch (Exception e) {
                // 한 사람이 실패해도 다음 사람은 계속
                log.warn("돌아보기 알림 실패 memberId={}", member.getMemberId(), e);
            }
        }
    }
}
