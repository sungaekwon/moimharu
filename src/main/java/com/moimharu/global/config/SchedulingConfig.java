package com.moimharu.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

// [추가]2026.12.27권성애 — @Scheduled(정해진 시각에 저절로 실행)를 켬
//   ReviewAlarmScheduler (오후 8 ~ 11시 정각 돌아보기 알림) · DailyTaskCleanupScheduler (매일 04:30 지운 할 일 정리)
//   스케줄러 스레드는 기본 1개 (scheduling-1) — 두 작업이 겹치는 시각이 없어서 충분
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
