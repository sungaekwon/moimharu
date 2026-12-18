package com.moimharu.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

// [추가]2026.12.16권성애 — @Scheduled(정해진 시간 실행)를 켜는 설정
// 지금은 비어 있음. 하루 돌아보기 알림 단계에서 DailyReviewAlarmScheduler 가 이 설정을 사용
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
