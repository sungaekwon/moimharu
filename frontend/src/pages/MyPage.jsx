// =====================================================================
// MyPage.jsx : 화면 12 내 정보 (주소 /me)
// [추가]2026.12.27권성애 14번
//   GET   /api/member/me        — 닉네임 · 로그인 방법 · 알림 설정
//   PATCH /api/member/me/alarm  — 알림 설정 저장 (스위치 하나만 바꿔도 다섯 칸 전부 보냄)
//   이 기기 알림 칸(pushCard) · 로그아웃은 홈에서 이리로 옮김
// =====================================================================
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import TabBar from '../TabBar.jsx'

// 로그인 방법 글자 (서버 LoginProvider 이름 → 화면 글자)
const PROVIDER_LABEL = { KAKAO: '카카오', NAVER: '네이버', GOOGLE: '구글' }

// 돌아보기 알림 시각 4개 (서버도 이 4개만 받음)
//   서버 응답은 "22:00:00" 이나 "22:00" 모양 → 앞 5글자(시:분)로 비교
const REVIEW_TIMES = [
  { value: '20:00', label: '오후 8시' },
  { value: '21:00', label: '9시' },
  { value: '22:00', label: '10시' },
  { value: '23:00', label: '11시' },
]

// 스위치 4개 (응답 · 요청의 칸 이름 그대로)
const ALARM_SWITCHES = [
  { key: 'newScheduleAlarmOn', label: '새 일정' },
  { key: 'attendAlarmOn', label: '참석' },
  { key: 'scheduleCancelAlarmOn', label: '일정 취소' },
  // [추가]2026.12.28권성애 19번 내가 모임장인 모임에서 누가 나가면
  { key: 'clubLeaveAlarmOn', label: '모임 나감 (모임장)' },
  { key: 'reviewAlarmOn', label: '돌아보기 알림' },
]

export default function MyPage({ pushCard, onLogout }) {
  const [me, setMe] = useState(null)
  const [message, setMessage] = useState('')

  useEffect(() => {
    async function loadMe() {
      const resp = await fetch('/api/member/me')
      if (!resp.ok) {
        setMessage('내 정보를 불러오지 못했어요 (' + resp.status + ')')
        return
      }
      setMe(await resp.json())
    }
    loadMe()
  }, [])

  // 오류 글자는 3초 뒤 자동으로 지움
  useEffect(() => {
    if (message === '') {
      return
    }
    const timer = setTimeout(() => setMessage(''), 3000)
    return () => clearTimeout(timer)
  }, [message])

  // 바꾼 칸만 덮어써서 다섯 칸 전부 저장 — 화면은 먼저 바꾸고, 실패하면 되돌림
  async function saveAlarm(change) {
    const before = me
    const next = { ...me, ...change }
    setMe(next)
    const resp = await fetch('/api/member/me/alarm', {
      method: 'PATCH',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        newScheduleAlarmOn: next.newScheduleAlarmOn,
        attendAlarmOn: next.attendAlarmOn,
        scheduleCancelAlarmOn: next.scheduleCancelAlarmOn,
        // [추가]2026.12.28권성애 19번
        clubLeaveAlarmOn: next.clubLeaveAlarmOn,
        reviewAlarmOn: next.reviewAlarmOn,
        reviewAlarmTime: next.reviewAlarmTime,
      }),
    })
    if (!resp.ok) {
      setMe(before)
      setMessage('알림 설정을 저장하지 못했어요 (' + resp.status + ')')
    }
  }

  return (
    <main className="page page-left page-tab">
      <div className="topbar">
        <h1 className="page-title">내 정보</h1>
      </div>

      {message && <p className="error">{message}</p>}

      {me && (
        <>
          {/* 닉네임 · 로그인 방법 (보기만, 닉네임 바꾸기는 나중에)
              카드 간격은 홈 할 일 카드의 .task-card(위아래 12px)를 같이 씀 */}
          <div className="card card-left task-card">
            <div className="task-card-title">{me.nickname}</div>
            <p className="empty-text">
              로그인 방법 · {me.loginProviders.map((p) => PROVIDER_LABEL[p] || p).join(' · ')}
            </p>
          </div>

          {/* [추가]2026.12.28권성애 19번 스위치 5개 (모임 나감 추가) */}
          {/* 알림 받기 — 스위치 4개 (11번 "이 모임 알림" 스위치와 같은 모양) */}
          <div className="card card-left task-card">
            <div className="task-card-title">알림 받기</div>
            {ALARM_SWITCHES.map((s) => (
              <div key={s.key} className="alarm-row">
                <span className="alarm-label">{s.label}</span>
                <button
                  type="button"
                  className={me[s.key] ? 'alarm-switch alarm-switch-on' : 'alarm-switch'}
                  aria-label={s.label + (me[s.key] ? ' 끄기' : ' 켜기')}
                  onClick={() => saveAlarm({ [s.key]: !me[s.key] })}
                >
                  <span className="alarm-switch-dot"></span>
                </button>
                <span className="alarm-state">{me[s.key] ? '켜짐' : '꺼짐'}</span>
              </div>
            ))}
            <p className="hint hint-left">모임마다 끄기는 모임 상세의 '이 모임 알림'</p>
          </div>

          {/* 돌아보기 알림 시간 — 돌아보기 알림을 끄면 상자 전체를 흐리게 + 누를 수 없음 (고른 시간은 그대로 남음) */}
          <div className={me.reviewAlarmOn ? 'card card-left task-card alarm-time-box' : 'card card-left task-card alarm-time-box alarm-time-box-off'}>
            <div className="task-card-title">돌아보기 알림 시간</div>
            <p className="empty-text">
              {me.reviewAlarmOn ? '그날 돌아보기를 안 썼을 때만, 하루 한 번 와요' : '돌아보기 알림을 켜면 고를 수 있어요'}
            </p>
            <div className="chips">
              {REVIEW_TIMES.map((t) => (
                <button
                  type="button"
                  key={t.value}
                  className={me.reviewAlarmTime.slice(0, 5) === t.value ? 'chip chip-selected' : 'chip'}
                  disabled={!me.reviewAlarmOn}
                  onClick={() => saveAlarm({ reviewAlarmTime: t.value })}
                >
                  {t.label}
                </button>
              ))}
            </div>
          </div>
        </>
      )}

      {/* 이 기기 알림 칸 (App.jsx 에서 받음 — 홈에서 옮김) */}
      {pushCard}

      {/* [추가]2026.12.29권성애 20번 의견 보내기 (불편 · 오류 · 제안 · 사진 1장) — 베타 뒤에도 계속 */}
      <Link to="/feedback" className="card card-left task-card feedback-link">
        <span>
          <span className="task-card-title">의견 보내기</span>
          <span className="empty-text feedback-link-sub">불편한 점 · 오류 · 제안 (사진 1장)</span>
        </span>
        <span className="feedback-link-arrow">›</span>
      </Link>

      <button className="button button-text" onClick={onLogout}>로그아웃</button>

      <TabBar />
    </main>
  )
}
