package com.moimharu.global.config;

import java.util.concurrent.Executor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

// [추가]2026.12.26권성애 — @Async(다른 스레드에서 실행)를 켜고, 알림 전용 스레드 묶음을 등록
//   @Async("notificationExecutor") ↔ @Bean(name = "notificationExecutor") 이름(글자)으로 연결
@Configuration
@EnableAsync
public class AsyncConfig {

    // 알림 창구: 스레드 2개 + 대기 줄 100칸 (서버가 작고 알림 양이 적음 → 밀리면 늘리기)
    @Bean(name = "notificationExecutor")
    public Executor notificationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(100);
        // 로그에 notification-1, notification-2 로 보임
        executor.setThreadNamePrefix("notification-");
        // 앱을 끌 때 줄에 남은 알림을 마저 보내고 끄기 (최대 10초)
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(10);
        executor.initialize();
        return executor;
    }
}
