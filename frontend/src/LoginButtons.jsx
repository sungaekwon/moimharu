// =====================================================================
// LoginButtons.jsx : 로그인 버튼 3개 (카카오 · 네이버 · 구글) — 01 로그인 화면 · 06-2 초대 화면에서 같이 씀
// [추가]2026.12.25권성애
//
// ④ 마지막 로그인 방법 기억 (같은 회원이 실수로 다른 곳으로 가입하는 것 줄이기)
//   - 서버가 아니라 "이 브라우저"에 저장 → 로그인 전이라 누구인지 몰라도 이 기기에서 지난번에 누른 곳을 알 수 있음
//   - 누를 때 : sessionStorage 'pendingLoginProvider' 에 적어 둠 (로그인을 취소할 수도 있으니 아직 확정 X)
//   - 로그인 성공 뒤 App 이 localStorage 'lastLoginProvider' 로 옮김 → 다음에 그 버튼 옆에 "지난번 로그인"
// 버튼 색 · 글자는 각 회사가 정한 모양을 따름 (카카오 노랑, 네이버 초록, 구글 흰 바탕 + 테두리)
// =====================================================================

const PROVIDERS = [
  { value: 'kakao', label: '카카오로 시작하기', className: 'button button-kakao' },
  { value: 'naver', label: '네이버로 시작하기', className: 'button button-naver' },
  { value: 'google', label: 'Google로 시작하기', className: 'button button-google' },
]

// onBeforeLogin : 이동하기 전에 할 일 (초대 화면은 초대 코드를 적어 둠). 없어도 됨
export default function LoginButtons({ onBeforeLogin }) {
  // 이 브라우저에서 지난번에 로그인한 곳 (처음이면 null)
  const lastLoginProvider = localStorage.getItem('lastLoginProvider')

  function handleLogin(provider) {
    if (onBeforeLogin) {
      onBeforeLogin()
    }
    sessionStorage.setItem('pendingLoginProvider', provider)
    // 페이지 전체가 카카오 · 네이버 · 구글로 넘어갔다가 돌아옴 (fetch 로 부르면 안 됨)
    window.location.href = '/oauth2/authorization/' + provider
  }

  return (
    <div className="login-buttons">
      {PROVIDERS.map((p) => (
        <button key={p.value} className={p.className} onClick={() => handleLogin(p.value)}>
          {p.label}
          {lastLoginProvider === p.value && <span className="last-login">지난번 로그인</span>}
        </button>
      ))}
    </div>
  )
}
