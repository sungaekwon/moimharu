// =====================================================================
// PushGuide.jsx : 이 기기에서 알림을 받으려면 할 일 (내 정보 "이 기기 알림" 칸 안)
// [추가]2026.12.27권성애 15번
//   status = App 의 pushStatus (push.js getPushStatus 결과)
//     iosNeedInstall : 아이폰 사파리 탭 → 홈 화면 추가 3단계
//     iosOld         : iOS 16.4 미만 → 업데이트 안내
//     inApp          : 카카오톡 등 앱 안 브라우저 → 다른 브라우저로 열기 + [주소 복사하기]
//     그 밖의 상태   : 아무것도 안 그림 (지금까지의 [알림 허용하기] · [테스트 발송])
// =====================================================================
import { useState } from "react";

export default function PushGuide({ status }) {
  // [주소 복사하기] 결과 글 ('' = 아직 안 누름)
  const [copyMessage, setCopyMessage] = useState("");

  // 지금 주소를 복사 — 앱 안 브라우저는 clipboard 가 막힌 곳이 있어 예전 방식(execCommand)으로 한 번 더
  async function handleCopyUrl() {
    // 지금 보고 있는 주소 그대로 (초대 링크로 왔으면 초대 주소)
    const url = window.location.href;
    try {
      await navigator.clipboard.writeText(url);
      setCopyMessage(
        "주소를 복사했어요. 크롬 · 삼성 인터넷 · 사파리 주소창에 붙여 넣어 주세요",
      );
    } catch (e) {
      const input = document.createElement("textarea");
      input.value = url;
      document.body.appendChild(input);
      input.select();
      const ok = document.execCommand("copy");
      document.body.removeChild(input);
      setCopyMessage(
        ok
          ? "주소를 복사했어요. 브라우저 주소창에 붙여 넣어 주세요"
          : "복사하지 못했어요. 주소: " + url,
      );
    }
  }

  if (status === "iosNeedInstall") {
    {
      /* [추가]2026.12.27권성애 최근 iOS 사파리는 공유가 ⋯ 메뉴 안에 있어서 같이 안내 */
    }
    <li className="push-guide-step">
      화면 아래 공유 버튼 ⇧ 누르기 (안 보이면 오른쪽 아래 ⋯ 메뉴 → 공유)
    </li>;

    return (
      <div className="push-guide">
        <p className="empty-text">
          아이폰은 사파리에서 홈 화면에 추가한 앱으로 열어야 알림을 받아요
        </p>
        <ol>
          <li className="push-guide-step">화면 아래 공유 버튼 ⇧ 누르기</li>
          <li className="push-guide-step">
            목록에서 <b>"홈 화면에 추가"</b> → 추가
          </li>
          <li className="push-guide-step">
            홈 화면의 <b>moim-haru 아이콘</b>으로 열기 → 내 정보 → [알림
            허용하기]
          </li>
        </ol>
        <p className="hint hint-left">
          iOS 16.4 이상 · 아이콘으로 연 앱에서 로그인을 한 번 더 해요
        </p>
      </div>
    );
  }

  if (status === "iosOld") {
    return (
      <div className="push-guide">
        <p className="empty-text">iOS 16.4 이상에서 알림을 받을 수 있어요</p>
        <ol>
          <li className="push-guide-step">설정 → 일반 → 소프트웨어 업데이트</li>
          <li className="push-guide-step">
            업데이트 뒤 사파리 공유 버튼 ⇧ → "홈 화면에 추가" → 아이콘으로 열기
          </li>
        </ol>
        <p className="hint hint-left">
          알림 없이도 모임 · 할 일 · 기록은 모두 쓸 수 있어요
        </p>
      </div>
    );
  }

  if (status === "inApp") {
    return (
      <div className="push-guide">
        <p className="empty-text">
          카카오톡 · 인스타그램 안의 브라우저는 알림을 받을 수 없어요
        </p>
        <ol>
          <li className="push-guide-step">오른쪽 위(아이폰은 아래) ⋮ 메뉴</li>
          <li className="push-guide-step">
            <b>"다른 브라우저로 열기"</b> (안드로이드 → 크롬 · 삼성 인터넷 /
            아이폰 → 사파리)
          </li>
          <li className="push-guide-step">
            그 브라우저에서 로그인 → [알림 허용하기] (아이폰은 홈 화면 추가까지)
          </li>
        </ol>
        <button type="button" className="button" onClick={handleCopyUrl}>
          주소 복사하기
        </button>
        <p className="hint hint-left">
          {copyMessage || "메뉴를 못 찾으면 주소를 복사해 브라우저에 붙여 넣기"}
        </p>
      </div>
    );
  }

  return null;
}
