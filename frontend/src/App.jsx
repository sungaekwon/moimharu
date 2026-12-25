// =====================================================================
// App.jsx : ★ 웹 푸시 테스트 화면 (임시) — 기능 개발 때 01 로그인 · 03 홈 화면으로 바뀜
// [추가]2026.12.16권성애
// [추가]2026.12.24권성애 01 로그인 화면 추가
//   처음 열면 GET /api/member/me → 401 이면 로그인 화면, 200 이면 (지금은) 푸시 테스트 화면
// [추가]2026.12.25권성애 로그인 뒤 주소로 화면 나누기 (react-router-dom)
//   /            : 푸시 테스트 화면 (임시 홈, 03 홈 화면을 만들면 바뀜) + "내 모임" 버튼
//   /club        : 04 내 모임 목록
//   /club/new    : 05 모임 만들기
//   /club/:clubId: 07 모임 상세
// [추가]2026.12.25권성애 /invite/:inviteCode : 06-2 초대 화면 (로그인 전에도 보임)
// =====================================================================
import { useEffect, useState } from 'react'
import { Link, Navigate, Route, Routes, useLocation, useNavigate } from 'react-router-dom'
import { subscribePush, requestTestPush } from './push.js'
import ClubListPage from './pages/ClubListPage.jsx'
import ClubCreatePage from './pages/ClubCreatePage.jsx'
import ClubDetailPage from './pages/ClubDetailPage.jsx'
// [추가]2026.12.25권성애 10번 08 일정 만들기
import ScheduleCreatePage from './pages/ScheduleCreatePage.jsx'
// [추가]2026.12.25권성애 06-2 초대 화면
import InvitePage from './pages/InvitePage.jsx'
// [추가]2026.12.25권성애 로그인 버튼 3개 (카카오 · 네이버 · 구글)
import LoginButtons from './LoginButtons.jsx'

export default function App() {
  const [message, setMessage] = useState('알림 허용 → 테스트 발송 순서로 눌러 보세요')
  const [busy, setBusy] = useState(false)
  // [추가]2026.12.24권성애 로그인한 내 정보 (undefined = 확인 중, null = 로그인 안 함)
  const [member, setMember] = useState(undefined)

  // [추가]2026.12.25권성애 지금 주소 (/invite/… 인지 보려고) · 화면 이동
  const location = useLocation()
  const navigate = useNavigate()

  // [추가]2026.12.24권성애 화면이 처음 열릴 때 한 번: 로그인했는지 확인
  useEffect(() => {
    getMember()
  }, [])

  // [추가]2026.12.25권성애 초대 링크로 와서 카카오 로그인을 하고 돌아온 경우 → 그 초대 화면으로 다시
  //   (로그인 뒤에는 스프링이 홈(/)으로 보내므로, InvitePage 가 적어 둔 코드를 보고 이동)
  useEffect(() => {
    const pendingInviteCode = sessionStorage.getItem('pendingInviteCode')
    if (member && pendingInviteCode) {
      sessionStorage.removeItem('pendingInviteCode')
      navigate('/invite/' + pendingInviteCode, { replace: true })
    }
  }, [member, navigate])

  // [추가]2026.12.24권성애 GET /api/member/me — 세션 쿠키(JSESSIONID)는 같은 주소라 브라우저가 알아서 붙임
  async function getMember() {
    try {
      const resp = await fetch('/api/member/me')
      if (resp.status === 401) {
        setMember(null)
        return
      }
      if (!resp.ok) {
        throw new Error('내 정보를 불러오지 못했어요 (' + resp.status + ')')
      }
      setMember(await resp.json())
      // [추가]2026.12.25권성애 로그인 성공 → 방금 누른 곳을 "지난번 로그인"으로 확정 (LoginButtons 참고)
      const pendingLoginProvider = sessionStorage.getItem('pendingLoginProvider')
      if (pendingLoginProvider) {
        localStorage.setItem('lastLoginProvider', pendingLoginProvider)
        sessionStorage.removeItem('pendingLoginProvider')
      }
    } catch (e) {
      setMember(null)
      setMessage(e.message)
    }
  }

  // [추가]2026.12.24권성애 POST /api/logout — 서버 세션 삭제 → 로그인 화면으로
  async function handleLogout() {
    await fetch('/api/logout', { method: 'POST' })
    setMember(null)
  }

  // 버튼 공통: 누르는 동안 버튼을 잠가서 두 번 눌리지 않게
  async function run(action) {
    setBusy(true)
    try {
      await action()
    } catch (e) {
      setMessage(e.message)
    } finally {
      setBusy(false)
    }
  }

  function handleSubscribe() {
    run(async () => {
      await subscribePush()
      setMessage('구독 완료! 이제 테스트 발송을 눌러 보세요')
    })
  }

  function handleTestPush() {
    run(async () => {
      const count = await requestTestPush()
      setMessage(count > 0 ? `${count}개 기기로 보냈어요. 알림과 진동을 확인해 보세요` : '보낼 구독이 없어요. 먼저 알림을 허용해 주세요')
    })
  }

  // [추가]2026.12.24권성애 로그인 확인 중 (잠깐 빈 화면 대신 글자)
  if (member === undefined) {
    return <main className="page"><p className="subtitle">불러오는 중…</p></main>
  }

  // [추가]2026.12.24권성애 01 로그인 화면
  //   버튼은 <a> 링크: 페이지 전체가 카카오로 넘어갔다가 돌아와야 해서 fetch 로 부르면 안 됨
  if (member === null) {
    // [추가]2026.12.25권성애 초대 링크는 로그인 전에도 모임 정보를 보여 줌 (그 화면 안에 로그인 버튼)
    if (location.pathname.startsWith('/invite/')) {
      return (
        <Routes>
          <Route path="/invite/:inviteCode" element={<InvitePage member={null} />} />
        </Routes>
      )
    }
    const loginError = new URLSearchParams(window.location.search).has('loginError')
    return (
      <main className="page">
        <img className="logo" src="/icon-192.png" alt="" />
        <h1 className="title">moim-haru</h1>
        <p className="subtitle">모임과 하루를 가볍게 기록해요</p>

        <div className="card">
          {loginError && <p className="message">로그인하지 못했어요. 다시 눌러 주세요</p>}
          {/* [추가]2026.12.25권성애 카카오 하나 → 카카오 · 네이버 · 구글 */}
          <LoginButtons />
        </div>

        {/* [추가]2026.12.25권성애 안내 글자 */}
        <p className="hint">닉네임(이름)만 받아요 (프로필 사진 · 이메일은 받지 않아요)<br />처음 가입한 방법으로 계속 로그인해 주세요</p>
      </main>
    )
  }

  // [추가]2026.12.25권성애 지금까지의 화면 = 임시 홈 (변수에 담아 Route 로 넘김)
  const homePage = (
    <main className="page">
      <img className="logo" src="/icon-192.png" alt="" />
      <h1 className="title">moim-haru</h1>
      {/* [추가]2026.12.24권성애 로그인한 닉네임 표시 */}
      <p className="subtitle">{member.nickname}님 · 웹 푸시 테스트</p>

      <div className="card">
        <p className="message">{message}</p>
        <button className="button button-primary" onClick={handleSubscribe} disabled={busy}>
          알림 허용하기
        </button>
        <button className="button" onClick={handleTestPush} disabled={busy}>
          테스트 발송
        </button>
      </div>

      {/* [추가]2026.12.25권성애 04 내 모임으로 가는 버튼 */}
      <Link to="/club" className="button button-link">
        내 모임
      </Link>

      {/* [추가]2026.12.24권성애 로그아웃 */}
      <button className="button button-text" onClick={handleLogout}>
        로그아웃
      </button>

      <p className="hint">아이폰은 사파리 공유 버튼 → "홈 화면에 추가" 후 그 아이콘으로 열어야 알림이 와요</p>
    </main>
  )

  // [추가]2026.12.25권성애 로그인 뒤: 주소에 맞는 화면
  return (
    <Routes>
      <Route path="/" element={homePage} />
      <Route path="/club" element={<ClubListPage />} />
      <Route path="/club/new" element={<ClubCreatePage />} />
      <Route path="/club/:clubId" element={<ClubDetailPage />} />
      {/* [추가]2026.12.25권성애 10번 08 일정 만들기 */}
      <Route path="/club/:clubId/schedule/new" element={<ScheduleCreatePage />} />
      {/* [추가]2026.12.25권성애 06-2 초대 화면 (로그인한 상태) */}
      <Route path="/invite/:inviteCode" element={<InvitePage member={member} />} />
      {/* 모르는 주소는 홈으로 */}
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
