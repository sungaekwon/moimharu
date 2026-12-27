package com.moimharu.daily;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import com.moimharu.daily.dto.DailyReviewRequest;
import com.moimharu.daily.dto.DailyReviewResponse;
import com.moimharu.daily.entity.DailyReview;
import com.moimharu.daily.entity.DailyTask;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// [추가]2026.12.27권성애 — 하루 돌아보기 업무 (getReview · saveReview)
//   날짜 규칙 (12/27 결정): 오늘 · 어제만 쓰고 고침, 그보다 지난 날은 보기만, 미래는 ✗
//     어제까지 여는 이유: 밤 10시 알림(14번)을 보고 자정을 넘겨 써도 그날 것으로 저장
//     나중에 풀기는 쉬움 (조건 한 줄 삭제) — 조이기는 이미 쌓인 데이터 때문에 어려움
@Service
@RequiredArgsConstructor
public class DailyReviewService {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final DailyReviewRepository dailyReviewRepository;
    private final DailyTaskRepository dailyTaskRepository;

    // 그날 돌아보기 + 할 일 진행 (안 쓴 날이면 written = false)
    @Transactional(readOnly = true)
    public DailyReviewResponse getReview(Long memberId, LocalDate date) {
        List<DailyTask> tasks = dailyTaskRepository.findAllByMemberIdAndTaskDate(memberId, date);
        int doneCount = (int) tasks.stream().filter(DailyTask::isDone).count();
        boolean editable = isEditable(date);

        return dailyReviewRepository.findByMemberIdAndReviewDate(memberId, date)
                .map(r -> new DailyReviewResponse(date, true, r.getMood(), r.getMemo(), r.getUpdatedAt(),
                        editable, doneCount, tasks.size()))
                .orElseGet(() -> new DailyReviewResponse(date, false, null, null, null,
                        editable, doneCount, tasks.size()));
    }

    // 쓰기 · 고치기: 날짜 확인(400) → 있으면 고침, 없으면 새로 저장
    @Transactional
    public void saveReview(Long memberId, DailyReviewRequest request) {
        LocalDate date = request.reviewDate();
        if (date.isAfter(today())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "아직 오지 않은 날은 쓸 수 없어요");
        }
        if (!isEditable(date)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "돌아보기는 오늘과 어제만 쓰고 고칠 수 있어요");
        }
        // 빈 메모는 null 로 (공백만 쓴 경우 포함)
        String memo = request.memo() == null || request.memo().isBlank() ? null : request.memo().trim();

        DailyReview review = dailyReviewRepository.findByMemberIdAndReviewDate(memberId, date).orElse(null);
        if (review != null) {
            // 고치기 — 트랜잭션 안이라 변경 감지로 UPDATE
            review.change(request.mood(), memo);
            return;
        }
        try {
            // 처음 쓰기 — [저장]을 아주 빠르게 두 번 누르면 두 요청 모두 "없음"을 보고 INSERT → 유니크에 걸림
            dailyReviewRepository.saveAndFlush(DailyReview.create(memberId, date, request.mood(), memo));
        } catch (DataIntegrityViolationException e) {
            // 잡은 뒤 409 를 "다시 던짐" → 트랜잭션은 롤백, 응답은 409 (11번 rollback-only 정리의 ⓑ 방식)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 저장됐어요. 새로고침해 주세요");
        }
    }

    // 오늘 · 어제만 true
    private boolean isEditable(LocalDate date) {
        LocalDate today = today();
        return !date.isAfter(today) && !date.isBefore(today.minusDays(1));
    }

    private LocalDate today() {
        return LocalDate.now(SEOUL);
    }
}
