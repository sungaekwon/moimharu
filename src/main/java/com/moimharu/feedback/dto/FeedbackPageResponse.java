package com.moimharu.feedback.dto;

import java.util.List;

// [추가]2026.12.29권성애 20-② 의견 목록 한 쪽 (사용자 · 운영자 공통)
//   items   : 이번 쪽의 의견 (최신순)
//   hasNext : 다음 쪽이 있으면 true → 화면에 [더 보기]
//   total   : 사용자 쪽 전체 개수 ("12건") — 운영자 쪽은 상태별 개수(counts)를 따로 보내서 null
public record FeedbackPageResponse(List<FeedbackResponse> items, boolean hasNext, Long total) {
}
