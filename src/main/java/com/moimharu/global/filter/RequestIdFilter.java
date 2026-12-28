package com.moimharu.global.filter;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.moimharu.member.MemberPrincipal;
import com.moimharu.member.MemberRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

// [추가]2026.12.28권성애 — 17번 요청마다 하는 일 두 가지
//   ① 요청 번호: 짧은 번호(예: a1b2c3d4)를 MDC 에 "req" 로 넣음 → logback 이 로그 줄마다 [req=a1b2c3d4] 로 찍음
//      응답 헤더 X-Request-Id 에도 넣음 → 화면 오류를 받은 사람이 번호를 알려 주면 그 요청의 로그를 바로 찾음
//   ② 오늘 쓴 사람: 로그인한 회원의 /api 요청이면 member.last_seen_at 을 하루 한 번만 갱신
//      (회원마다 "마지막으로 적은 날"을 서버 메모리에 기억 → 같은 날 두 번째 요청부터는 DB 에 안 감)
//   @Component 필터는 스프링 시큐리티 필터 뒤에서 돌아서 로그인 정보(SecurityContext)를 읽을 수 있음
//     (그래서 시큐리티 안에서 찍히는 로그 — 로그인 처리 등 — 에는 req 번호가 비어 있을 수 있음)
@Slf4j
@Component
@RequiredArgsConstructor
public class RequestIdFilter extends OncePerRequestFilter {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    // [추가]2026.12.28권성애 — 이 시간(ms) 이상 걸린 요청은 "느린 요청"으로 로그에 남김
    private static final long SLOW_REQUEST_MS = 1000;

    private final MemberRepository memberRepository;

    // 회원 번호 → last_seen_at 을 마지막으로 적은 날 (앱을 다시 시작하면 비어서 그날 한 번 더 적음 — 괜찮음)
    private final Map<Long, LocalDate> lastSeenDay = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws ServletException, IOException {
        // ① UUID 앞 8글자면 하루 요청 수로는 충분히 안 겹침
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put("req", requestId);

        resp.setHeader("X-Request-Id", requestId);

        // [추가]2026.12.28권성애 — 요청 시작 시각 (걸린 시간 계산용)
        long start = System.currentTimeMillis();

        try {
            // ② /api 요청만 (화면 파일 · 아이콘 요청은 셀 필요 없음)
            if (req.getRequestURI().startsWith("/api/")) {
                touchLastSeen();
            }
            chain.doFilter(req, resp);
        } finally {
            // 스레드는 다음 요청에 다시 쓰이므로 꼭 지움 (안 지우면 다른 요청 로그에 번호가 남음)

            // [추가]2026.12.28권성애 — 문제 있는 /api 요청만 한 줄 (느림: 1초 이상 · 거절/실패: 상태 400 이상)
            // 정상 요청은 안 남겨서 로그가 짧게 유지됨 · MDC 를 지우기 전에 찍어야 [req=번호]가 붙음
            if (req.getRequestURI().startsWith("/api/")) {
                long ms = System.currentTimeMillis() - start;
                int status = resp.getStatus();
                if (ms >= SLOW_REQUEST_MS || status >= 400) {
                    log.info("요청 {} {} {} {}ms", req.getMethod(), req.getRequestURI(), status, ms);
                }
            }

            MDC.remove("req");
        }
    }

    // 로그인한 회원이고 오늘 아직 안 적었으면 last_seen_at 적기
    private void touchLastSeen() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof MemberPrincipal principal)) {
            return;
        }
        Long memberId = principal.getMemberId();
        LocalDate today = LocalDate.now(SEOUL);
        if (today.equals(lastSeenDay.get(memberId))) {
            return;
        }
        try {
            memberRepository.findById(memberId).ifPresent(member -> {
                member.touchLastSeen();
                // 트랜잭션 밖이라 변경 감지가 없음 → save 로 UPDATE
                memberRepository.save(member);
            });
            lastSeenDay.put(memberId, today);
        } catch (Exception e) {
            // 기록 실패가 본래 요청을 막으면 안 됨
            log.warn("last_seen_at 갱신 실패 memberId={}", memberId, e);
        }
    }
}
