package com.moimharu.daily;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import com.moimharu.club.ClubRepository;
import com.moimharu.club.entity.Club;
import com.moimharu.daily.dto.DailyTaskResponse;
import com.moimharu.daily.dto.HomeResponse;
import com.moimharu.daily.entity.DailyReview;
import com.moimharu.daily.entity.DailyTask;
import com.moimharu.schedule.ClubScheduleRepository;
import com.moimharu.schedule.entity.ClubSchedule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// [추가]2026.12.26권성애 — 03 홈 묶음 (설계의 GET /api/home: 그날 할 일 + 진행률 + 한 주 점 + 내일 모임)
@Service
@RequiredArgsConstructor
public class HomeService {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final DailyTaskRepository dailyTaskRepository;
    private final ClubScheduleRepository clubScheduleRepository;
    private final ClubRepository clubRepository;
    // [추가]2026.12.27권성애 13번 홈 "오늘 돌아보기" 카드
    private final DailyReviewRepository dailyReviewRepository;

    @Transactional(readOnly = true)
    public HomeResponse getHome(Long memberId, LocalDate date) {
        // 1) 그날 할 일 — 시간대(enum 순서) → 완료는 아래 → 만든 순서
        List<DailyTask> tasks = dailyTaskRepository.findAllByMemberIdAndTaskDate(memberId, date).stream()
                .sorted(Comparator.comparing(DailyTask::getTimeSlot)
                        .thenComparing(DailyTask::isDone)
                        .thenComparing(DailyTask::getCreatedAt))
                .toList();

        // 2) 내일 모임 (늘 오늘 기준 내일)
        LocalDate tomorrow = LocalDate.now(SEOUL).plusDays(1);
        List<ClubSchedule> tomorrowSchedules = clubScheduleRepository.findTomorrowByMemberId(memberId, tomorrow);

        // 3) 모임 이름을 한 번에 (할 일 배지 + 내일 모임)
        List<Long> clubIds = new ArrayList<>(tasks.stream().map(DailyTask::getClubId).filter(Objects::nonNull).toList());
        tomorrowSchedules.forEach(s -> clubIds.add(s.getClubId()));
        Map<Long, String> clubNameMap = clubRepository.findAllById(clubIds.stream().distinct().toList()).stream()
                .collect(Collectors.toMap(Club::getClubId, Club::getName));

        List<DailyTaskResponse> taskItems = tasks.stream()
                .map(t -> new DailyTaskResponse(t.getDailyTaskId(), t.getTaskDate(), t.getTitle(), t.getTimeSlot(),
                        t.getClubId(), t.getClubId() == null ? null : clubNameMap.get(t.getClubId()),
                        t.isDone(), t.getDoneAt()))
                .toList();
        int doneCount = (int) tasks.stream().filter(DailyTask::isDone).count();

        // 4) 고른 날짜의 한 주(월 ~ 일) 중 할 일이 있는 날짜
        LocalDate monday = date.with(DayOfWeek.MONDAY);
        List<LocalDate> taskDates = dailyTaskRepository.findAllByMemberIdAndTaskDateBetween(memberId, monday, monday.plusDays(6)).stream()
                .map(DailyTask::getTaskDate)
                .distinct()
                .sorted()
                .toList();

        List<HomeResponse.TomorrowScheduleItem> tomorrowItems = tomorrowSchedules.stream()
                .map(s -> new HomeResponse.TomorrowScheduleItem(s.getClubId(), clubNameMap.getOrDefault(s.getClubId(), "(모임)"),
                        s.getClubScheduleId(), s.getScheduleDate(), s.getStartTime(), s.getPlace()))
                .toList();

        // [추가]2026.12.27권성애 5) 고른 날짜의 돌아보기 (홈은 묶음 API 1개 — 따로 부르지 않게 여기에 같이)
        DailyReview review = dailyReviewRepository.findByMemberIdAndReviewDate(memberId, date).orElse(null);

        return new HomeResponse(date, taskItems, doneCount, tasks.size(), taskDates, tomorrowItems,
                review == null ? null : review.getMood(), review == null ? null : review.getMemo());
    }
}
