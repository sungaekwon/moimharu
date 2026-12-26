package com.moimharu.daily;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import com.moimharu.club.ClubMemberRepository;
import com.moimharu.daily.dto.DailyTaskCreateRequest;
import com.moimharu.daily.entity.DailyTask;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// [추가]2026.12.26권성애 — 할 일 업무 (12/15 설계: createTask · changeTaskDone · deleteTask)
//   날짜 규칙 (12/26 결정)
//     지난 날  : 추가 ✗  체크 ✗  삭제 ✗  (보기만 — 13번 기록의 완료율이 바뀌지 않게)
//     오늘     : 추가 ○  체크 ○  삭제 ○
//     내일 이후: 추가 ○  체크 ✗  삭제 ○  (아직 안 한 일을 미리 체크하지 않게)
//   [추가]2026.12.26권성애 삭제 = 소프트 삭제 (deleted_at), 30일 안에는 되돌리기 가능 (restoreTask)
@Service
@RequiredArgsConstructor
public class DailyTaskService {

    // 서버 시간대와 상관없이 한국 날짜로 "오늘"
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final DailyTaskRepository dailyTaskRepository;
    private final ClubMemberRepository clubMemberRepository;

    // 09 할 일 추가: 지난 날(400) → 모임을 골랐으면 그 모임 멤버인지(403) → 저장
    // @return 새 할 일 번호
    @Transactional
    public Long createTask(Long memberId, DailyTaskCreateRequest request) {
        if (request.taskDate().isBefore(today())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "지난 날에는 할 일을 추가할 수 없어요");
        }
        if (request.clubId() != null && !clubMemberRepository.existsByClubIdAndMemberId(request.clubId(), memberId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "내가 들어간 모임만 연결할 수 있어요");
        }
        DailyTask task = dailyTaskRepository.save(DailyTask.create(memberId, request.taskDate(),
                request.title().trim(), request.timeSlot(), request.clubId()));
        return task.getDailyTaskId();
    }

    // 체크 · 체크 해제: 내 할 일인지(404) → 오늘 할 일인지(400) → 저장
    @Transactional
    public void changeTaskDone(Long memberId, Long taskId, boolean done) {
        DailyTask task = findMyTask(memberId, taskId);
        if (!task.getTaskDate().isEqual(today())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    task.getTaskDate().isBefore(today()) ? "지난 날은 바꿀 수 없어요" : "체크는 그날 할 수 있어요");
        }
        // 트랜잭션 안이라 save 없이도 끝날 때 UPDATE 됨 (변경 감지)
        task.changeDone(done);
    }

    // 할 일 삭제: 내 할 일인지(404) → 지난 날이 아닌지(400) → 삭제
    // [추가]2026.12.26권성애 진짜 DELETE 대신 지운 시각만 적음 (소프트 삭제)
    @Transactional
    public void deleteTask(Long memberId, Long taskId) {
        DailyTask task = findMyTask(memberId, taskId);
        if (task.getTaskDate().isBefore(today())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "지난 날은 바꿀 수 없어요");
        }
        // 트랜잭션 안이라 변경 감지로 UPDATE daily_task SET deleted_at = …
        task.markDeleted();
    }

    // [추가]2026.12.26권성애 되돌리기: 지운 할 일 중 내 것인지(404) → 30일 안인지(400) → 지난 날이 아닌지(400) → 지운 시각 비우기
    @Transactional
    public void restoreTask(Long memberId, Long taskId) {
        DailyTask task = dailyTaskRepository.findDeletedById(taskId)
                .filter(t -> t.getMemberId().equals(memberId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "되돌릴 할 일이 없어요"));
        if (task.getDeletedAt().isBefore(LocalDateTime.now(SEOUL).minusDays(30))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "지운 지 30일이 지나 되돌릴 수 없어요");
        }
        if (task.getTaskDate().isBefore(today())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "지난 날은 바꿀 수 없어요");
        }
        task.restore();
    }

    // 남의 할 일이면 "없음"(404)으로 — 남의 할 일 번호가 있는지조차 알려 주지 않음
    private DailyTask findMyTask(Long memberId, Long taskId) {
        return dailyTaskRepository.findById(taskId)
                .filter(task -> task.getMemberId().equals(memberId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "할 일이 없어요"));
    }

    private LocalDate today() {
        return LocalDate.now(SEOUL);
    }
}
