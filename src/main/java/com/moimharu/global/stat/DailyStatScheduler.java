package com.moimharu.global.stat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import com.moimharu.push.entity.NotificationStatus;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// [추가]2026.12.28권성애 — 17번 하루 지표 한 줄 (매일 23:55)
//   예) 하루 지표 2026-12-28 · 회원 2(+0) · 오늘 쓴 사람 2 · 할 일 3(완료 2) · 돌아보기 1 · 알림 SENT 4 FAILED 0 · 오류 로그 0
//   → moimharu.log 에 남음: grep "하루 지표" 로 날마다 비교 / 22번 숫자 기록에서 표로 쌓을 재료
//   → 나중에 슬랙 연결 때 이 한 줄을 슬랙으로도 보내면 됨 (만드는 곳이 여기 한 곳)
//   숫자는 JPQL 로 직접 셈 (레포지토리 메서드를 따로 만들지 않음) — DailyTask 는 @SQLRestriction 이 붙어 지운 할 일은 빠짐
@Slf4j
@Component
@RequiredArgsConstructor
public class DailyStatScheduler {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final EntityManager entityManager;
    private final MeterRegistry meterRegistry;

    // 오류 로그 수는 "앱이 켜진 뒤 모두"로만 셀 수 있어서, 지난번 값을 기억해 두고 차이를 냄
    private double lastErrorCount = 0;

    // 23:55 = 그날 숫자가 거의 다 모인 뒤 · 자정 전 (돌아보기 알림 23시와 안 겹침)
    @Scheduled(cron = "0 55 23 * * *", zone = "Asia/Seoul")
    // @Scheduled(cron = "0 * * * * *", zone = "Asia/Seoul")
    @Transactional(readOnly = true)
    public void logDailyStat() {
        LocalDate today = LocalDate.now(SEOUL);
        LocalDateTime start = today.atStartOfDay();

        long memberCount = count("SELECT COUNT(m) FROM Member m", null, null);
        long newMember = count("SELECT COUNT(m) FROM Member m WHERE m.createdAt >= :start", "start", start);
        long activeMember = count("SELECT COUNT(m) FROM Member m WHERE m.lastSeenAt >= :start", "start", start);
        long taskCount = count("SELECT COUNT(t) FROM DailyTask t WHERE t.taskDate = :day", "day", today);
        long taskDone = count("SELECT COUNT(t) FROM DailyTask t WHERE t.taskDate = :day AND t.done = true", "day",
                today);
        long reviewCount = count("SELECT COUNT(r) FROM DailyReview r WHERE r.reviewDate = :day", "day", today);
        long sent = countNotification(NotificationStatus.SENT, start);
        long failed = countNotification(NotificationStatus.FAILED, start);
        long errorLog = errorLogSinceLast();

        // [추가]2026.12.28권성애 18번 — 힙 사용량 · 상한 (MB). 날마다 쌓아서 계속 오르기만 하는지(누수) 보기
        log.info(
                "하루 지표 {} · 회원 {}(+{}) · 오늘 쓴 사람 {} · 할 일 {}(완료 {}) · 돌아보기 {} · 알림 SENT {} FAILED {} · 오류 로그 {} · 힙 {}MB/{}MB",
                today, memberCount, newMember, activeMember, taskCount, taskDone, reviewCount, sent, failed, errorLog,
                heapUsedMb(), heapMaxMb());
    }

    // COUNT JPQL 하나 실행 (파라미터 0개 또는 1개)
    private long count(String jpql, String name, Object value) {
        var query = entityManager.createQuery(jpql, Long.class);
        if (name != null) {
            query.setParameter(name, value);
        }
        return query.getSingleResult();
    }

    // 오늘 만들어진 알림 기록 중 상태별 개수
    private long countNotification(NotificationStatus status, LocalDateTime start) {
        return entityManager.createQuery(
                "SELECT COUNT(n) FROM NotificationLog n WHERE n.status = :status AND n.createdAt >= :start", Long.class)
                .setParameter("status", status)
                .setParameter("start", start)
                .getSingleResult();
    }

    // Actuator 가 자동으로 세는 logback.events (level=error) — 지난번(어제 23:55 또는 앱 시작) 뒤로
    // 늘어난 만큼
    private long errorLogSinceLast() {
        Counter counter = meterRegistry.find("logback.events").tag("level", "error").counter();
        if (counter == null) {
            return 0;
        }
        double now = counter.count();
        long diff = (long) (now - lastErrorCount);
        lastErrorCount = now;
        return diff;
    }

    // [추가]2026.12.28권성애 18번 — 지금 힙에서 쓰고 있는 양 (MB)
    // totalMemory = JVM 이 OS 에서 받아 둔 힙, freeMemory = 그중 빈 곳 → 둘의 차이 = 실제로 쓰는 양
    // (쓰레기 수거 직전이면 크게, 직후면 작게 나옴 → 하루 한 번 값은 "대략"으로 보고 며칠 흐름을 봄)
    private long heapUsedMb() {
        Runtime runtime = Runtime.getRuntime();
        return (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
    }

    // [추가]2026.12.28권성애 18번 — 힙 상한 (MB) = JAVA_OPTS 의 -Xmx320m (GC 방식에 따라 조금 작게 보일
    // 수 있음)
    private long heapMaxMb() {
        return Runtime.getRuntime().maxMemory() / (1024 * 1024);
    }
}
