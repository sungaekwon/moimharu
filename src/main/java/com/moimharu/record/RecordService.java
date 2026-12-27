package com.moimharu.record;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.moimharu.club.ClubRepository;
import com.moimharu.club.entity.Club;
import com.moimharu.daily.DailyReviewRepository;
import com.moimharu.daily.DailyTaskRepository;
import com.moimharu.daily.dto.DailyTaskResponse;
import com.moimharu.daily.dto.HomeResponse;
import com.moimharu.daily.entity.DailyReview;
import com.moimharu.daily.entity.DailyTask;
import com.moimharu.daily.entity.Mood;
import com.moimharu.member.MemberRepository;
import com.moimharu.record.dto.RecordResponse;
import com.moimharu.schedule.ClubScheduleRepository;
import com.moimharu.schedule.entity.ClubSchedule;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// [추가]2026.12.27권성애 — 내 기록 (getMonthRecord · getDayRecord)
//   한 달 = SELECT 3번 (할 일 · 돌아보기 · 참석 일정)으로 모아서 날짜별로 나눔 (날짜마다 부르면 31번 × 3)
@Service
@RequiredArgsConstructor
public class RecordService {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final DailyTaskRepository dailyTaskRepository;
    private final DailyReviewRepository dailyReviewRepository;
    private final ClubScheduleRepository clubScheduleRepository;
    private final ClubRepository clubRepository;
    private final MemberRepository memberRepository;

    // 월 달력 + 요약: 가입한 달 ~ 이번 달만 (그 밖은 400)
    // [추가]2026.12.27권성애 뒤쪽 끝 = 이번 달과 할 일이 있는 마지막 달 중 늦은 달 (미리 적은 할 일을 볼 수 있게)
    @Transactional(readOnly = true)
    public RecordResponse getMonthRecord(Long memberId, YearMonth month) {
        YearMonth firstMonth = YearMonth.from(memberRepository.findById(memberId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "회원 정보가 없어요"))
                .getCreatedAt());
        YearMonth thisMonth = YearMonth.now(SEOUL);
        // [추가]2026.12.27권성애 할 일이 없으면 이번 달, 있으면 둘 중 늦은 달
        YearMonth lastMonth = dailyTaskRepository.findLatestTaskDateByMemberId(memberId)
                .map(YearMonth::from)
                .filter(m -> m.isAfter(thisMonth))
                .orElse(thisMonth);
        if (month.isBefore(firstMonth) || month.isAfter(lastMonth)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "가입한 달부터 할 일을 적은 마지막 달까지 볼 수 있어요");
        }

        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        LocalDate today = LocalDate.now(SEOUL);

        // 1) 한 달치를 한 번에
        Map<LocalDate, List<DailyTask>> taskMap = dailyTaskRepository.findAllByMemberIdAndTaskDateBetween(memberId, start, end).stream()
                .collect(Collectors.groupingBy(DailyTask::getTaskDate));
        Map<LocalDate, DailyReview> reviewMap = dailyReviewRepository.findAllByMemberIdAndReviewDateBetween(memberId, start, end).stream()
                .collect(Collectors.toMap(DailyReview::getReviewDate, Function.identity()));
        Map<LocalDate, Long> attendMap = clubScheduleRepository.findAttendedByMemberId(memberId, start, end).stream()
                .collect(Collectors.groupingBy(ClubSchedule::getScheduleDate, Collectors.counting()));

        // 2) 1일 ~ 말일 칸 만들기 + 요약 (오늘까지만 셈)
        List<RecordResponse.RecordDayItem> days = new ArrayList<>();
        int doneSum = 0;
        int totalSum = 0;
        int attendSum = 0;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            List<DailyTask> tasks = taskMap.getOrDefault(d, List.of());
            int done = (int) tasks.stream().filter(DailyTask::isDone).count();
            int attend = attendMap.getOrDefault(d, 0L).intValue();
            DailyReview review = reviewMap.get(d);
            days.add(new RecordResponse.RecordDayItem(d, done, tasks.size(),
                    review == null ? null : review.getMood(), review == null ? null : review.getMemo(),
                    attend, null, null));
            if (!d.isAfter(today)) {
                doneSum += done;
                totalSum += tasks.size();
                attendSum += attend;
            }
        }
        int doneRate = totalSum == 0 ? 0 : Math.round(doneSum * 100f / totalSum);

        // [추가]2026.12.27권성애 기분별 쓴 날 수 — enum 순서(최고 → 지침)로 5개 모두 넣고 0부터 셈
        Map<Mood, Integer> moodCount = new LinkedHashMap<>();
        for (Mood mood : Mood.values()) {
            moodCount.put(mood, 0);
        }
        reviewMap.values().forEach(r -> moodCount.merge(r.getMood(), 1, Integer::sum));

        return new RecordResponse(month.toString(), firstMonth.toString(), lastMonth.toString(),
                doneRate, reviewMap.size(), attendSum, moodCount, days);
    }

    // 날짜를 누르면: 그날 할 일 · 돌아보기 · 참석한 모임
    @Transactional(readOnly = true)
    public RecordResponse.RecordDayItem getDayRecord(Long memberId, LocalDate date) {
        List<DailyTask> tasks = dailyTaskRepository.findAllByMemberIdAndTaskDate(memberId, date).stream()
                .sorted(Comparator.comparing(DailyTask::getTimeSlot).thenComparing(DailyTask::getCreatedAt))
                .toList();
        List<ClubSchedule> schedules = clubScheduleRepository.findAttendedByMemberId(memberId, date, date);
        DailyReview review = dailyReviewRepository.findByMemberIdAndReviewDate(memberId, date).orElse(null);

        // 모임 이름을 한 번에 (할 일 배지 + 참석한 모임)
        List<Long> clubIds = new ArrayList<>(tasks.stream().map(DailyTask::getClubId).filter(Objects::nonNull).toList());
        schedules.forEach(s -> clubIds.add(s.getClubId()));
        Map<Long, String> clubNameMap = clubRepository.findAllById(clubIds.stream().distinct().toList()).stream()
                .collect(Collectors.toMap(Club::getClubId, Club::getName));

        List<DailyTaskResponse> taskItems = tasks.stream()
                .map(t -> new DailyTaskResponse(t.getDailyTaskId(), t.getTaskDate(), t.getTitle(), t.getTimeSlot(),
                        t.getClubId(), t.getClubId() == null ? null : clubNameMap.get(t.getClubId()),
                        t.isDone(), t.getDoneAt()))
                .toList();
        List<HomeResponse.TomorrowScheduleItem> scheduleItems = schedules.stream()
                .map(s -> new HomeResponse.TomorrowScheduleItem(s.getClubId(), clubNameMap.getOrDefault(s.getClubId(), "(모임)"),
                        s.getClubScheduleId(), s.getScheduleDate(), s.getStartTime(), s.getPlace()))
                .toList();
        int done = (int) tasks.stream().filter(DailyTask::isDone).count();

        return new RecordResponse.RecordDayItem(date, done, tasks.size(),
                review == null ? null : review.getMood(), review == null ? null : review.getMemo(),
                schedules.size(), taskItems, scheduleItems);
    }
}
