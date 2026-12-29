// =====================================================================
// App.jsx : 로그인 확인 · 주소별 화면 · "이 기기 알림" 칸
// [추가]2026.12.16권성애
// [추가]2026.12.27권성애 16번 임시 표시 정리 — 지금 하는 일
//   ① 처음 열면 GET /api/member/me → 401 이면 01 로그인 화면, 200 이면 주소에 맞는 화면
//   ② "이 기기 알림" 칸(pushCard)을 만들어 화면 12 내 정보로 넘김 (알림 허용하기 · 시험 알림 보내기)
//   ③ 아래는 지금까지의 기록 (처음엔 웹 푸시 테스트 화면이었음)
// [추가]2026.12.24권성애 01 로그인 화면 추가
//   처음 열면 GET /api/member/me → 401 이면 로그인 화면, 200 이면 (지금은) 푸시 테스트 화면
// [추가]2026.12.25권성애 로그인 뒤 주소로 화면 나누기 (react-router-dom)
//   /            : 푸시 테스트 화면 (임시 홈, 03 홈 화면을 만들면 바뀜) + "내 모임" 버튼
//   /club        : 04 내 모임 목록
//   /club/new    : 05 모임 만들기
//   /club/:clubId: 07 모임 상세
// [추가]2026.12.25권성애 /invite/:inviteCode : 06-2 초대 화면 (로그인 전에도 보임)
// [추가]2026.12.27권성애 13번 /review?date= : 하루 돌아보기 · /record?month= : 내 기록
// [추가]2026.12.27권성애 14번 /me : 화면 12 내 정보 (이 기기 알림 칸 · 로그아웃을 홈에서 옮김)
// =====================================================================
import { useEffect, useState } from 'react'
import { Link, Navigate, Route, Routes, useLocation, useNavigate } from 'react-router-dom'
// [추가]2026.12.26권성애 getPushStatus (이 기기 알림 상태)
import { subscribePush, requestTestPush, getPushStatus } from './push.js'
import ClubListPage from './pages/ClubListPage.jsx'
import ClubCreatePage from './pages/ClubCreatePage.jsx'
import ClubDetailPage from './pages/ClubDetailPage.jsx'
// [추가]2026.12.26권성애 12번 03 홈 · 09 할 일 추가
import HomePage from './pages/HomePage.jsx'
import TaskCreatePage from './pages/TaskCreatePage.jsx'
// [추가]2026.12.27권성애 13번 하루 돌아보기 · 내 기록
import ReviewPage from './pages/ReviewPage.jsx'
import RecordPage from './pages/RecordPage.jsx'
// [추가]2026.12.27권성애 14번 화면 12 내 정보
import MyPage from './pages/MyPage.jsx'
// [추가]2026.12.29권성애 20번 의견 보내기 · 운영 탭 · 회원 정보 통로
import FeedbackPage from './pages/FeedbackPage.jsx'
import AdminPage from './pages/AdminPage.jsx'
// [추가]2026.12.29권성애 20-② 운영 탭 의견 자세히
import AdminFeedbackPage from './pages/AdminFeedbackPage.jsx'
import { MemberContext } from './MemberContext.js'
// [추가]2026.12.29권성애 오류 화면 (없는 주소 → 404)
import ErrorPage from './pages/ErrorPage.jsx'
// [추가]2026.12.25권성애 10번 08 일정 만들기
import ScheduleCreatePage from './pages/ScheduleCreatePage.jsx'
// [추가]2026.12.25권성애 06-2 초대 화면
import InvitePage from './pages/InvitePage.jsx'
// [추가]2026.12.25권성애 로그인 버튼 3개 (카카오 · 네이버 · 구글)
import LoginButtons from './LoginButtons.jsx'
// [추가]2026.12.27권성애 15번 아이폰 · 앱 안 브라우저 안내
import PushGuide from './PushGuide.jsx'

// [추가]2026.12.26권성애 휴대폰인지 (PC 에만 윈도우 알림 설정 안내를 붙이려고)
const isMobile = /Android|iPhone|iPad/i.test(navigator.userAgent)

// [추가]2026.12.26권성애 이 기기 알림 상태별 글
const PUSH_STATUS_TEXT = {
  loading: '확인 중…',
  unsupported: '이 브라우저는 알림을 못 받아요',
  default: '아직 허용 안 함',
  denied: '꺼짐',
  notConnected: '연결 안 됨',
  on: '켜짐',
  // [추가]2026.12.27권성애 15번
  iosNeedInstall: '홈 화면에 추가 필요',
  iosOld: 'iOS 업데이트 필요',
  inApp: '다른 브라우저로 열기',
}

export default function App() {
  // [추가]2026.12.26권성애 처음 안내 글 바꿈 (테스트 홈 → 진짜 홈)
  const [message, setMessage] = useState('알림을 허용하면 모임 소식(새 일정 · 참석)을 받아요')
  const [busy, setBusy] = useState(false)
  // [추가]2026.12.26권성애 이 기기 알림 상태 (getPushStatus 결과)
  const [pushStatus, setPushStatus] = useState('loading')
  // [추가]2026.12.26권성애 홈 맨 아래 알림 칸을 펼쳤는지 (켜짐이면 닫아 두고, 켜짐이 아니면 늘 펼침)
  const [pushOpen, setPushOpen] = useState(false)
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

  // [추가]2026.12.26권성애 이 기기 알림 상태 다시 확인 → 상태에 맞는 안내 글
  async function refreshPushStatus() {
    const status = await getPushStatus()
    setPushStatus(status)
    if (status === 'denied') {
      setMessage('알림이 꺼져 있어요. 주소창 왼쪽 자물쇠(ⓘ) → 사이트 권한 → 알림 "허용"으로 바꾼 뒤, 아래 버튼을 다시 눌러 주세요')
    } else if (status === 'notConnected') {
      setMessage('알림은 허용돼 있는데 이 기기가 아직 연결되지 않았어요. 아래 [알림 허용하기]를 눌러 주세요')
    } else if (status === 'on') {
      setMessage(isMobile ? '이 기기에서 알림을 받아요' : '이 기기에서 알림을 받아요. PC 는 윈도우 설정 → 시스템 → 알림에서 Chrome · Edge 가 켜짐이어야 보여요')
    } else if (status === 'unsupported') {
      // [추가]2026.12.27권성애 아이폰 안내는 PushGuide 로 옮김 → 그 밖의 브라우저 글
      setMessage('이 브라우저는 알림을 받을 수 없어요. 크롬 · 삼성 인터넷 · 엣지 · 사파리로 열어 주세요')
    } else {
      // [추가]2026.12.27권성애 iosNeedInstall · iosOld · inApp 은 PushGuide 가 단계로 안내 (글 없음)
      setMessage('')
    }
  }

  // [추가]2026.12.26권성애 로그인한 뒤 한 번 이 기기 알림 상태 확인
  //   켜짐이면 구독을 서버에 한 번 더 저장 (팝업 없음 — 서버 기록이 지워졌어도 다시 맞춰짐)
  useEffect(() => {
    if (!member) {
      return
    }
    async function checkPush() {
      const status = await getPushStatus()
      if (status === 'on') {
        try {
          await subscribePush()
        } catch (e) {
          // 다시 저장이 실패해도 화면 안내는 그대로
        }
      }
      refreshPushStatus()
    }
    checkPush()
  }, [member])

  function handleSubscribe() {
    run(async () => {
      await subscribePush()
      // [추가]2026.12.26권성애 성공하면 상태 · 안내 글을 다시 (PC 는 윈도우 알림 설정 안내까지)
      await refreshPushStatus()
    })
  }

  function handleTestPush() {
    run(async () => {
      const count = await requestTestPush()
      // [추가]2026.12.27권성애 PC 는 진동이 없어 "알림이 오는지"로 (1분 안에 다시 누르면 requestTestPush 가 안내 글로 던짐)
      setMessage(count > 0 ? `${count}개 기기로 보냈어요. 알림이 오는지 확인해 보세요` : '보낼 구독이 없어요. 먼저 알림을 허용해 주세요')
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

  // [추가]2026.12.26권성애 임시 홈(웹 푸시 테스트) → 03 진짜 홈(HomePage.jsx)
  //   "이 기기 알림" 칸만 여기서 만들어 홈 맨 아래로 넘김 (알림 상태 · 버튼은 App 이 관리, 화면 12 때 옮김)
  // [추가]2026.12.27권성애 14번 홈 → 화면 12 내 정보(MyPage)로 넘김. 홈에는 pushStatus 만 (꺼짐 한 줄 안내)
  // [추가]2026.12.26권성애 켜짐이 아니면(할 일이 있는 상태) 숨기지 않고 펼침
  const pushBodyOpen = pushOpen || pushStatus !== 'on'
  const pushCard = (
    <div className="card push-card">
      {/* [추가]2026.12.26권성애 한 줄 요약 — 켜짐일 때만 펼치기 · 접기 */}
      <button type="button" className="push-toggle" onClick={() => setPushOpen(!pushOpen)} disabled={pushStatus !== 'on'}>
        <span className="push-status">이 기기 알림: <b>{PUSH_STATUS_TEXT[pushStatus]}</b></span>
        {pushStatus === 'on' && <span className="push-toggle-text">{pushOpen ? '접기 ▲' : '펼치기 ▼'}</span>}
      </button>
      {/* [추가]2026.12.27권성애 글이 없을 때(PushGuide 가 안내)는 빈 줄도 안 보이게 */}
      {pushBodyOpen && message && <p className="message">{message}</p>}
      {/* [추가]2026.12.27권성애 15번 아이폰 홈 화면 추가 · iOS 업데이트 · 다른 브라우저로 열기 (그 밖의 상태는 아무것도 안 그림) */}
      <PushGuide status={pushStatus} />
      {/* [추가]2026.12.27권성애 [알림 허용하기]는 허용할 수 있는 3가지 상태에서만 */}
      {(pushStatus === 'default' || pushStatus === 'denied' || pushStatus === 'notConnected') && (
        <button className="button button-primary" onClick={handleSubscribe} disabled={busy}>
          알림 허용하기
        </button>
      )}
      {/* [추가]2026.12.27권성애 16번 임시 [테스트 발송] → 정식 [시험 알림 보내기] (켜짐 + 펼쳤을 때) */}
      {pushStatus === 'on' && pushOpen && (
        <button className="button" onClick={handleTestPush} disabled={busy}>
          시험 알림 보내기
        </button>
      )}
    </div>
  )

  // [추가]2026.12.25권성애 로그인 뒤: 주소에 맞는 화면
  // [추가]2026.12.29권성애 20번 MemberContext 로 감쌈 → TabBar 가 member.role 을 보고 운영 탭을 보여 줌
  return (
    <MemberContext.Provider value={member}>
    <Routes>
      {/* [추가]2026.12.26권성애 03 홈 · 09 할 일 추가 */}
      {/* [추가]2026.12.27권성애 홈은 pushCard · onLogout 대신 pushStatus (알림이 켜짐이 아니면 맨 위 한 줄) */}
      <Route path="/" element={<HomePage member={member} pushStatus={pushStatus} />} />
      <Route path="/task/new" element={<TaskCreatePage />} />
      {/* [추가]2026.12.27권성애 13번 하루 돌아보기 · 내 기록 */}
      <Route path="/review" element={<ReviewPage />} />
      <Route path="/record" element={<RecordPage />} />
      {/* [추가]2026.12.27권성애 14번 화면 12 내 정보 */}
      <Route path="/me" element={<MyPage pushCard={pushCard} onLogout={handleLogout} />} />
      {/* [추가]2026.12.29권성애 20번 의견 보내기 · 운영 탭 (운영자가 아니면 홈으로) */}
      <Route path="/feedback" element={<FeedbackPage />} />
      <Route path="/admin" element={member.role === 'ADMIN' ? <AdminPage /> : <Navigate to="/" replace />} />
      {/* [추가]2026.12.29권성애 20-② 의견 자세히 (운영자만) */}
      <Route path="/admin/feedback/:feedbackId" element={member.role === 'ADMIN' ? <AdminFeedbackPage /> : <Navigate to="/" replace />} />
      <Route path="/club" element={<ClubListPage />} />
      <Route path="/club/new" element={<ClubCreatePage />} />
      <Route path="/club/:clubId" element={<ClubDetailPage />} />
      {/* [추가]2026.12.25권성애 10번 08 일정 만들기 */}
      <Route path="/club/:clubId/schedule/new" element={<ScheduleCreatePage />} />
      {/* [추가]2026.12.25권성애 06-2 초대 화면 (로그인한 상태) */}
      <Route path="/invite/:inviteCode" element={<InvitePage member={member} />} />
      {/* 모르는 주소는 홈으로 */}
      {/* [추가]2026.12.29권성애 홈으로 조용히 보내던 것 → 404 화면 */}
      <Route path="*" element={<ErrorPage kind="notFound" />} />
    </Routes>
    </MemberContext.Provider>
  )
}
