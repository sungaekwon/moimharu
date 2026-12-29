package com.moimharu.feedback;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.moimharu.feedback.dto.FeedbackPageResponse;
import com.moimharu.feedback.dto.FeedbackResponse;
import com.moimharu.feedback.dto.FeedbackUpdateRequest;
import com.moimharu.feedback.entity.Feedback;
import com.moimharu.feedback.entity.FeedbackCategory;
import com.moimharu.feedback.entity.FeedbackScreen;
import com.moimharu.feedback.entity.FeedbackStatus;
import com.moimharu.feedback.event.FeedbackCreatedEvent;
import com.moimharu.global.file.ImageStorage;
import com.moimharu.member.MemberRepository;
import com.moimharu.member.entity.Member;
import com.moimharu.member.entity.MemberRole;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

// [추가]2026.12.29권성애 20번 — 의견 보내기 · 내가 보낸 의견 · 사진 보기 · 운영 탭 목록
@Service
@RequiredArgsConstructor
public class FeedbackService {

    // [추가]2026.12.29권성애 20-② 한 쪽 크기 상한 (주소로 size=10000 같은 값을 보내도 50 까지만)
    private static final int MAX_PAGE_SIZE = 50;

    private final FeedbackRepository feedbackRepository;
    private final MemberRepository memberRepository;
    private final ImageStorage imageStorage;
    private final ApplicationEventPublisher eventPublisher;

    // 의견 보내기 — 글 확인(400) → 사진 저장(있으면) → 한 줄 저장 → 운영자 알림 이벤트 (커밋 뒤)
    //   ★ 사진을 먼저 디스크에 쓰고 DB 저장이 실패하면 사진 파일만 남음 (드묾 · 운영자가 가끔 정리)
    @Transactional
    public Long create(Long memberId, String category, String screen, String content, MultipartFile image) {
        String text = content == null ? "" : content.trim();
        if (text.isEmpty() || text.length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "내용은 1 ~ 500자로 써 주세요");
        }
        FeedbackCategory feedbackCategory = parse(FeedbackCategory.class, category, "종류");
        FeedbackScreen feedbackScreen = parse(FeedbackScreen.class, screen, "화면");

        String imageName = imageStorage.save(image);
        Feedback feedback = feedbackRepository.save(Feedback.create(memberId, feedbackCategory, feedbackScreen, text, imageName));

        String head = text.length() > 30 ? text.substring(0, 30) + "…" : text;
        eventPublisher.publishEvent(new FeedbackCreatedEvent(feedback.getFeedbackId(), feedbackCategory, head));
        return feedback.getFeedbackId();
    }

    // 내가 보낸 의견 (최신순, 닉네임은 안 채움)
    // [추가]2026.12.29권성애 20-② 한 쪽씩 (page 0 부터) + 다음 쪽 있나 + 전체 개수
    @Transactional(readOnly = true)
    public FeedbackPageResponse findMine(Long memberId, int page, int size) {
        Slice<Feedback> slice = feedbackRepository.findAllByMemberIdOrderByCreatedAtDesc(memberId, pageOf(page, size));
        List<FeedbackResponse> items = slice.getContent().stream()
                .map(f -> FeedbackResponse.of(f, null))
                .toList();
        return new FeedbackPageResponse(items, slice.hasNext(), feedbackRepository.countByMemberId(memberId));
    }

    // 사진 읽기 — 보낸 본인이나 운영자만 (아니면 404 로 "없는 것처럼")
    @Transactional(readOnly = true)
    public Feedback findForImage(Long memberId, Long feedbackId) {
        Feedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "의견이 없어요"));
        boolean isOwner = feedback.getMemberId().equals(memberId);
        if ((!isOwner && !isAdmin(memberId)) || feedback.getImageName() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "사진이 없어요");
        }
        return feedback;
    }

    // 운영 탭 — 고른 상태의 목록 + 상태별 개수 (0 인 상태도 0 으로)
    //   {"counts": {"RECEIVED": 2, "CHECKED": 1, "DONE": 0, "REJECTED": 0}, "items": [ … ], "hasNext": false}
    // [추가]2026.12.29권성애 20-② 한 쪽씩 + hasNext
    @Transactional(readOnly = true)
    public Map<String, Object> findForAdmin(String status, int page, int size) {
        FeedbackStatus feedbackStatus = parse(FeedbackStatus.class, status, "상태");

        Map<FeedbackStatus, Long> counts = new EnumMap<>(FeedbackStatus.class);
        for (FeedbackStatus s : FeedbackStatus.values()) {
            counts.put(s, 0L);
        }
        for (Object[] row : feedbackRepository.countGroupByStatus()) {
            counts.put((FeedbackStatus) row[0], (Long) row[1]);
        }

        Slice<Feedback> slice = feedbackRepository.findAllByStatusOrderByCreatedAtDesc(feedbackStatus, pageOf(page, size));
        List<Feedback> list = slice.getContent();
        // 닉네임: 보낸 사람들을 한 번에 찾음 (한 명씩 찾지 않게)
        Map<Long, String> nicknames = new HashMap<>();
        memberRepository.findAllById(list.stream().map(Feedback::getMemberId).distinct().toList())
                .forEach(m -> nicknames.put(m.getMemberId(), m.getNickname()));
        List<FeedbackResponse> items = list.stream()
                .map(f -> FeedbackResponse.of(f, nicknames.getOrDefault(f.getMemberId(), "(탈퇴)")))
                .toList();

        return Map.of("counts", counts, "items", items, "hasNext", slice.hasNext());
    }

    // [추가]2026.12.29권성애 20-② 운영자 자세히 (닉네임 포함)
    @Transactional(readOnly = true)
    public FeedbackResponse findDetail(Long feedbackId) {
        Feedback feedback = findFeedback(feedbackId);
        String nickname = memberRepository.findById(feedback.getMemberId()).map(Member::getNickname).orElse("(탈퇴)");
        return FeedbackResponse.of(feedback, nickname);
    }

    // [추가]2026.12.29권성애 20-② 운영자 저장 — 상태 · 답 (보낸 사람에게 알림은 안 보냄)
    @Transactional
    public void update(Long feedbackId, FeedbackUpdateRequest request) {
        findFeedback(feedbackId).changeStatus(request.status(), request.adminReply());
    }

    private Feedback findFeedback(Long feedbackId) {
        return feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "의견이 없어요"));
    }

    // [추가]2026.12.29권성애 20-② page 는 0 이상, size 는 1 ~ 50
    private PageRequest pageOf(int page, int size) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE));
    }

    private boolean isAdmin(Long memberId) {
        return memberRepository.findById(memberId).map(Member::getRole).orElse(MemberRole.USER) == MemberRole.ADMIN;
    }

    // 글자 → enum (모르는 값이면 400)
    private <E extends Enum<E>> E parse(Class<E> type, String value, String label) {
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, label + " 값이 올바르지 않아요");
        }
    }
}
