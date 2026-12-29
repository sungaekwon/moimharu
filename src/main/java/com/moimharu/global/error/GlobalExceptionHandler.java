package com.moimharu.global.error;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

// [추가]2026.12.29권성애 오류 화면 — 예상 못 한 오류를 "요청 번호가 살아 있을 때" 기록
//   위치: 스프링(DispatcherServlet) 안 = RequestIdFilter 의 chain.doFilter 줄 안쪽
//     → 예외가 필터 밖(Tomcat)까지 올라가기 전에 여기서 받음 → MDC 의 req 번호가 아직 있음
//   ① 일부러 던지는 오류(ResponseStatusException 400 · 403 · 404) · 스프링 기본 오류(405 · 413 · 입력값 400 등)
//      → 부모 ResponseEntityExceptionHandler 가 지금처럼 그 상태 코드로 응답 (여기서 ERROR 로 안 남김)
//   ② 그 밖의 모든 예외(NullPointerException · DB 오류 …) → 아래 handleUnexpected
//      ERROR [req=7f3c91ab] 한 줄 + 원인(스택) → 500 {"message":"잠깐 문제가 생겼어요","requestId":"7f3c91ab"}
//      ★ 사용자에게는 정해진 글과 번호만 (자바 예외 내용 · 내부 정보는 안 보냄)
//   나중에 슬랙 연결 때 handleUnexpected 한 곳에서 웹훅을 보내면 됨
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpected(Exception e, HttpServletRequest req) {
        String requestId = MDC.get("req");
        log.error("예상 못 한 오류 {} {}", req.getMethod(), req.getRequestURI(), e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "잠깐 문제가 생겼어요", "requestId", requestId == null ? "" : requestId));
    }
}
