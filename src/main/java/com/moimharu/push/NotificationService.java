package com.moimharu.push;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

import com.moimharu.club.ClubMemberRepository;
import com.moimharu.club.ClubRepository;
import com.moimharu.club.entity.Club;
import com.moimharu.club.event.ClubLeftEvent;
import com.moimharu.feedback.entity.FeedbackCategory;
import com.moimharu.feedback.event.FeedbackCreatedEvent;
import com.moimharu.member.MemberRepository;
import com.moimharu.member.entity.Member;
import com.moimharu.member.entity.MemberRole;
import com.moimharu.push.entity.NotificationLog;
import com.moimharu.push.entity.NotificationType;
import com.moimharu.push.entity.PushSubscription;
import com.moimharu.schedule.AttendanceRepository;
import com.moimharu.schedule.ClubScheduleRepository;
import com.moimharu.schedule.entity.ClubSchedule;
import com.moimharu.schedule.event.AttendanceCreatedEvent;
import com.moimharu.schedule.event.ScheduleCanceledEvent;
import com.moimharu.schedule.event.ScheduleCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

// [추가]2026.12.26권성애 — 알림 업무 (12/15 설계: notifyNewSchedule · notifyAttendance + 일정 취소 notifyScheduleCancel)
//   NotificationEventListener 가 알림 스레드에서 부름 (커밋 뒤)
//
//   ★ 클래스 · 메서드에 @Transactional 을 일부러 붙이지 않음
//     기록 한 줄 저장 · 상태 바꾸기를 레포지토리 메서드 하나씩 "각자 짧은 트랜잭션"으로 처리
//     → 같은 알림이 겹쳐 유니크(uk_notification_log)에 걸려도 그 한 줄만 실패하고 나머지 사람은 계속 보냄
//     → 푸시 서버를 기다리는 동안 DB 연결을 붙잡고 있지 않음
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final ClubScheduleRepository clubScheduleRepository;
    private final ClubRepository clubRepository;
    private final ClubMemberRepository clubMemberRepository;
    private final MemberRepository memberRepository;
    private final AttendanceRepository attendanceRepository;
    private final PushSubscriptionRepository pushSubscriptionRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final PushSender pushSender;

    // [추가]2026.12.28권성애 알림 보관 시간(초) — 기기가 꺼져 있으면 이 시간 안에 켜질 때만 받음
    //   돌아보기 알림 2시간 (밤 알림이 다음 날 아침에 오지 않게), 새 일정 · 참석 · 일정 취소 1일
    private static final int REVIEW_TTL_SECONDS = 7200;
    private static final int DEFAULT_TTL_SECONDS = 86400;

    // 새 일정 — 만든 사람을 뺀 멤버 중 (이 모임 알림 켬 + 새 일정 알림 켬)
    //   예) [아침산책] 새 일정 / 권성애님이 12/28(월) 오전 7:00 일정을 만들었어요 · 가야공원 정문 앞
    public void notifyNewSchedule(ScheduleCreatedEvent event) {
        ClubSchedule schedule = clubScheduleRepository.findById(event.scheduleId()).orElse(null);
        if (schedule == null) {
            // 커밋 뒤 알림 스레드가 돌기 전에 지워진 경우 → 보내지 않음
            return;
        }
        Club club = clubRepository.findById(schedule.getClubId()).orElse(null);
        if (club == null) {
            return;
        }
        String body = nickname(event.creatorId()) + "님이 "
                + whenText(schedule.getScheduleDate(), schedule.getStartTime()) + " 일정을 만들었어요 · " + schedule.getPlace();
        List<Long> receiverIds = receiverIds(club.getClubId(), event.creatorId(), Member::isNewScheduleAlarmOn, null);

        sendAll(receiverIds, NotificationType.NEW_SCHEDULE, String.valueOf(schedule.getClubScheduleId()),
                toPayload("[" + club.getName() + "] 새 일정", body, "/club/" + club.getClubId()));
    }

    // 참석 — 참석한 본인을 뺀 멤버 중 (이 모임 알림 켬 + 참석 알림 켬). 같은 사람 · 같은 일정은 한 번만 ("12:3")
    //   예) [아침산책] 참석 / rnjstjd****님이 12/28(월) 오전 7:00 일정에 참석해요 (참석 2 / 3명)
    public void notifyAttendance(AttendanceCreatedEvent event) {
        ClubSchedule schedule = clubScheduleRepository.findById(event.scheduleId()).orElse(null);
        if (schedule == null) {
            return;
        }
        Club club = clubRepository.findById(schedule.getClubId()).orElse(null);
        if (club == null) {
            return;
        }
        // 알림 글의 인원 = 보내는 순간 기준
        int attendCount = attendanceRepository.findAllByClubScheduleIdIn(List.of(schedule.getClubScheduleId())).size();
        int memberCount = clubMemberRepository.findAllByClubId(club.getClubId()).size();
        String body = nickname(event.attendeeId()) + "님이 "
                + whenText(schedule.getScheduleDate(), schedule.getStartTime())
                + " 일정에 참석해요 (참석 " + attendCount + " / " + memberCount + "명)";
        List<Long> receiverIds = receiverIds(club.getClubId(), event.attendeeId(), Member::isAttendAlarmOn, null);

        sendAll(receiverIds, NotificationType.ATTEND, schedule.getClubScheduleId() + ":" + event.attendeeId(),
                toPayload("[" + club.getName() + "] 참석", body, "/club/" + club.getClubId()));
    }

    // 일정 취소 — 그 일정에 참석했던 사람 중 (지운 사람 빼고, 이 모임 알림 켬 + 일정 취소 알림 켬)
    //   일정 · 참석 줄은 이미 지워짐 → 이벤트에 담아 둔 값으로
    //   예) [아침산책] 일정 취소 / 12/28(월) 오전 7:00 가야공원 정문 앞 일정이 취소됐어요
    public void notifyScheduleCancel(ScheduleCanceledEvent event) {
        if (event.attendeeIds().isEmpty()) {
            return;
        }
        Club club = clubRepository.findById(event.clubId()).orElse(null);
        if (club == null) {
            return;
        }
        String body = whenText(event.scheduleDate(), event.startTime()) + " " + event.place() + " 일정이 취소됐어요";
        List<Long> receiverIds = receiverIds(club.getClubId(), event.deleterId(), Member::isScheduleCancelAlarmOn, event.attendeeIds());

        sendAll(receiverIds, NotificationType.SCHEDULE_CANCEL, String.valueOf(event.scheduleId()),
                toPayload("[" + club.getName() + "] 일정 취소", body, "/club/" + club.getClubId()));
    }

    // [추가]2026.12.28권성애 19번 모임 나감 — 모임장에게만 (이 모임 알림 켬 + 모임 나감 알림 켬)
    //   멤버 줄은 이미 지워짐 → 이벤트에 담아 둔 닉네임으로
    //   예) [아침산책] 모임 나감 / ○○님이 모임을 나갔어요
    public void notifyClubLeave(ClubLeftEvent event) {
        Club club = clubRepository.findById(event.clubId()).orElse(null);
        if (club == null) {
            return;
        }
        List<Long> receiverIds = receiverIds(club.getClubId(), event.leaverId(), Member::isClubLeaveAlarmOn,
                List.of(event.leaderId()));
        String targetKey = event.clubId() + ":" + event.leaverId() + ":" + LocalDate.now(ZoneId.of("Asia/Seoul"));

        sendAll(receiverIds, NotificationType.CLUB_LEAVE, targetKey,
                toPayload("[" + club.getName() + "] 모임 나감", event.leaverNickname() + "님이 모임을 나갔어요",
                        "/club/" + club.getClubId()));
    }

    // [추가]2026.12.29권성애 20번 새 의견 — 운영자(ADMIN) 모두에게 (모임 · 알림 스위치와 상관없이)
    //   예) [의견] 오류 · 네이버 로그인 뒤 흰 화면 → 누르면 운영 탭(/admin)
    public void notifyFeedback(FeedbackCreatedEvent event) {
        List<Long> adminIds = memberRepository.findAllByRole(MemberRole.ADMIN).stream()
                .map(Member::getMemberId)
                .toList();
        String label = event.category() == FeedbackCategory.ERROR ? "오류"
                : event.category() == FeedbackCategory.INCONVENIENCE ? "불편" : "제안";
        sendAll(adminIds, NotificationType.FEEDBACK_NEW, String.valueOf(event.feedbackId()),
                toPayload("[의견] " + label, event.contentHead(), "/admin"));
    }

    // [추가]2026.12.27권성애 14번 돌아보기 알림 — 한 사람에게, 하루 한 번 (target_key = 날짜, 유니크라 다시 돌아도 안 겹침)
    //   ReviewAlarmScheduler 가 오후 8 ~ 11시 정각에 부름 (스케줄러 스레드)
    //   예) [모임하루] 오늘 하루 어땠나요? / 할 일 2 / 3 완료 · 돌아보기를 남겨 보세요
    public void notifyReview(Long memberId, LocalDate date, int doneCount, int totalCount) {
        String body = (totalCount == 0 ? "오늘은 할 일이 없었어요" : "할 일 " + doneCount + " / " + totalCount + " 완료")
                + " · 돌아보기를 남겨 보세요";
        sendAll(List.of(memberId), NotificationType.REVIEW_REMINDER, date.toString(),
                toPayload("[모임하루] 오늘 하루 어땠나요?", body, "/review?date=" + date));
    }

    // 받는 사람 고르기: 이 모임 알림 켬 → (onlyIds 가 있으면 그 안에서만) → 본인 빼기 → 종류별 칸 켬
    private List<Long> receiverIds(Long clubId, Long excludeId, Predicate<Member> typeAlarmOn, Collection<Long> onlyIds) {
        List<Long> clubAlarmIds = clubMemberRepository.findAlarmMemberIds(clubId).stream()
                .filter(id -> !id.equals(excludeId))
                .filter(id -> onlyIds == null || onlyIds.contains(id))
                .toList();
        return memberRepository.findAllById(clubAlarmIds).stream()
                .filter(typeAlarmOn)
                .map(Member::getMemberId)
                .toList();
    }

    // 받는 사람마다: 이미 보냈으면 건너뜀 → 기록(READY) → 그 사람 기기 모두에 발송 → SENT / FAILED
    private void sendAll(List<Long> receiverIds, NotificationType type, String targetKey, String payload) {
        // [추가]2026.12.28권성애 종류에 맞는 보관 시간
        int ttlSeconds = type == NotificationType.REVIEW_REMINDER ? REVIEW_TTL_SECONDS : DEFAULT_TTL_SECONDS;
        for (Long receiverId : receiverIds) {
            if (notificationLogRepository.existsByMemberIdAndNotificationTypeAndTargetKey(receiverId, type, targetKey)) {
                continue;
            }
            NotificationLog notificationLog;
            try {
                // saveAndFlush: 바로 INSERT → 동시에 같은 알림이 겹치면 여기서 유니크에 걸림
                notificationLog = notificationLogRepository.saveAndFlush(NotificationLog.create(receiverId, type, targetKey));
            } catch (DataIntegrityViolationException e) {
                // 다른 알림 스레드가 먼저 기록함 = 이미 보냄
                continue;
            }

            List<PushSubscription> subscriptions = pushSubscriptionRepository.findAllByMemberId(receiverId);
            if (subscriptions.isEmpty()) {
                notificationLog.markFailed("기기 없음 (알림 허용 안 함)");
                notificationLogRepository.save(notificationLog);
                continue;
            }

            int successCount = 0;
            String failReason = null;
            for (PushSubscription subscription : subscriptions) {
                // [추가]2026.12.28권성애 보관 시간 같이 넘김
                int status = pushSender.send(subscription, payload, ttlSeconds);
                if (status >= 200 && status < 300) {
                    successCount++;
                } else {
                    failReason = "푸시 서버 응답 " + status;
                    if (status == 404 || status == 410) {
                        // 알림을 끄거나 브라우저 데이터를 지움 → 죽은 주소라 삭제 (sendTestPush 와 같은 규칙)
                        pushSubscriptionRepository.delete(subscription);
                        log.info("만료된 구독 삭제 subscriptionId={}", subscription.getPushSubscriptionId());
                    }
                }
            }
            if (successCount > 0) {
                notificationLog.markSent();
            } else {
                notificationLog.markFailed(failReason);
            }
            // 트랜잭션 밖이라 변경 감지가 없음 → save 로 UPDATE
            notificationLogRepository.save(notificationLog);
            log.info("알림 {} memberId={} target={} 성공 기기 {}/{}", type, receiverId, targetKey, successCount, subscriptions.size());
        }
    }

    private String nickname(Long memberId) {
        return memberRepository.findById(memberId).map(Member::getNickname).orElse("멤버");
    }

    // 2026-12-28 + 07:00 → "12/28(월) 오전 7:00" (화면 clubLabel.js 의 dateLabel · timeLabel 과 같은 모양)
    private String whenText(LocalDate date, LocalTime time) {
        String day = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.KOREAN);
        int hour = time.getHour();
        String ampm = hour < 12 ? "오전" : "오후";
        int hour12 = hour % 12 == 0 ? 12 : hour % 12;
        return date.getMonthValue() + "/" + date.getDayOfMonth() + "(" + day + ") "
                + ampm + " " + hour12 + ":" + String.format("%02d", time.getMinute());
    }

    // sw.js 가 읽는 모양 {"title":…, "body":…, "url":…}
    //   모임 이름 · 장소에 " 나 \ 가 들어가도 JSON 이 깨지지 않게 바꿔 적음
    private String toPayload(String title, String body, String url) {
        return "{\"title\":\"" + escape(title) + "\",\"body\":\"" + escape(body) + "\",\"url\":\"" + escape(url) + "\"}";
    }

    private String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }
}
