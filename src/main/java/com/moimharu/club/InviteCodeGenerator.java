package com.moimharu.club;

import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.stereotype.Component;

// [추가]2026.12.25권성애 — 초대 링크용 무작위 코드 만들기
//   SecureRandom 16바이트(128비트) → URL 에 써도 되는 Base64 글자 22자 (예: Qm3x_Fv8a-2LkP0sT9wYcA)
//   맞혀서 남의 모임에 들어올 수 없을 만큼 경우의 수가 큼
@Component
public class InviteCodeGenerator {

    private final SecureRandom random = new SecureRandom();

    public String generate() {
        byte[] bytes = new byte[16];
        random.nextBytes(bytes);
        // withoutPadding: 끝의 == 를 빼서 22자로
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
