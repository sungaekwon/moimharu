package com.moimharu.daily;

import java.time.LocalDateTime;
import java.time.ZoneId;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

// [추가]2026.12.27권성애 — 14번 지운 할 일 30일 정리 (매일 04:30)
//   12번 소프트 삭제: 지우면 deleted_at 만 적고 30일 동안 되돌리기 가능 → 30일이 지나면 여기서 진짜 DELETE
//   04:30 = 서버의 다른 작업과 안 겹치는 시각 (DB 백업 03:00 · 03:30, 인증서 갱신 월 04:00)
@Slf4j
@Component
@RequiredArgsConstructor
public class DailyTaskCleanupScheduler {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final DailyTaskRepository dailyTaskRepository;

    @Scheduled(cron = "0 30 4 * * *", zone = "Asia/Seoul")
    public void purgeDeletedTask() {
        // restoreTask 의 "30일 안" 기준과 같게 (한국 시각 지금 - 30일)
        LocalDateTime before = LocalDateTime.now(SEOUL).minusDays(30);
        int count = dailyTaskRepository.deleteByDeletedAtBefore(before);
        log.info("지운 할 일 정리 {}건 (지운 시각이 {} 보다 앞)", count, before);
    }
}
