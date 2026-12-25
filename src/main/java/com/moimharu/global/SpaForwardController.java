package com.moimharu.global;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// [추가]2026.12.16권성애 — 리액트 화면 주소로 새로고침해도 index.html 을 돌려주기
//
// 리액트는 화면 이동을 브라우저 안에서 하므로 /club/3 같은 주소의 파일이 서버에 없다.
// 그 주소로 새로고침하면 404 가 나므로, 점(.)이 없는 주소(= 파일이 아닌 화면 주소)는 index.html 로 넘긴다.
//   (?!api$) : 첫 경로가 api 인 주소는 제외 (API 는 컨트롤러가 처리)
//   [^\\.]*  : 점이 없는 것만 (sw.js · icon-192.png 같은 파일은 static 에서 그대로 제공)
// 지금은 두 단계 주소(/a, /a/b)까지 처리. 더 깊은 화면 주소가 생기면 패턴을 추가
// [추가]2026.12.25권성애 10번 일정 만들기 화면(/club/3/schedule/new) 때문에 세 · 네 단계 주소도 추가
@Controller
public class SpaForwardController {

    @GetMapping({"/{path:(?!api$)[^\\.]*}", "/{path:(?!api$)[^\\.]*}/{sub:[^\\.]*}",
            // [추가]2026.12.25권성애 세 단계 · 네 단계 주소
            "/{path:(?!api$)[^\\.]*}/{sub:[^\\.]*}/{sub2:[^\\.]*}",
            "/{path:(?!api$)[^\\.]*}/{sub:[^\\.]*}/{sub2:[^\\.]*}/{sub3:[^\\.]*}"})
    public String forward() {
        return "forward:/index.html";
    }
}
