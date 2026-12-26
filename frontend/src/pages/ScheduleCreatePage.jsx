// =====================================================================
// ScheduleCreatePage.jsx : 08 일정 만들기 (주소 /club/모임번호/schedule/new)
// [추가]2026.12.25권성애
//   GET  /api/club/{clubId}           — 모임 이름 · 정기 요일 (날짜 칸 점 힌트)
//   POST /api/club/{clubId}/schedule  — 201 {"scheduleId": n} → 07 상세로 돌아감
//   400 = 지난 시간 / 입력값 오류, 403 = 멤버 아님
//
//   날짜: 한 주 7칸 (월 ~ 일). ‹ › 로 주 이동 — 이번 주에서는 ‹ 꺼짐, 오늘보다 앞 날짜는 누를 수 없음
//         정기 요일(월 · 수 · 금 등)에는 작은 점 → "보통 이 요일에 만나요" 힌트
//         [추가]2026.12.26권성애 같은 날짜 · 시간 일정이 이미 있으면 확인 창 한 번 (막지는 않음, findSameTimeSchedule)
//         [추가]2026.12.26권성애 정기 요일이 없으면 점 안내 숨김 · 날짜를 고르면 오류 글자 지움 (handleSelectDate)
//         칸이 좁아서 칸에는 날짜 숫자만, 월은 제목 줄에 한 번 ("12월", 주가 두 달에 걸치면 "12월 ~ 1월")
// =====================================================================
import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
// [추가]2026.12.26권성애 getThisMonday 를 clubLabel.js 에서 가져옴
import { dayValueOf, timeLabel, toDateValue, weekLabelOf, dateLabel, getThisMonday } from '../clubLabel.js'

// [추가]2026.12.26권성애 getThisMonday 는 clubLabel.js 로 옮김 (홈 · 할 일 추가와 같이 씀)

export default function ScheduleCreatePage() {
  const { clubId } = useParams()
  const navigate = useNavigate()

  const [club, setClub] = useState(null)
  // 0 = 이번 주, 1 = 다음 주 …
  const [weekOffset, setWeekOffset] = useState(0)
  // 고른 날짜 '2026-12-28' (처음에는 안 고름)
  const [scheduleDate, setScheduleDate] = useState('')
  const [startTime, setStartTime] = useState('07:00')
  const [place, setPlace] = useState('')
  const [memo, setMemo] = useState('')
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  // [추가]2026.12.26권성애 이 모임의 다가오는 일정 (같은 날짜 · 시간 확인용 — 10번 GET /api/club/{clubId}/schedule 재사용)
  const [upcomingSchedules, setUpcomingSchedules] = useState([])

  useEffect(() => {
    async function loadClub() {
      const resp = await fetch('/api/club/' + clubId)
      if (!resp.ok) {
        setMessage(resp.status === 403 ? '이 모임의 멤버만 일정을 만들 수 있어요' : '모임을 불러오지 못했어요 (' + resp.status + ')')
        return
      }
      setClub(await resp.json())
      // [추가]2026.12.26권성애 다가오는 일정도 같이 (실패해도 일정 만들기는 그대로 가능)
      const scheduleResp = await fetch('/api/club/' + clubId + '/schedule')
      if (scheduleResp.ok) {
        setUpcomingSchedules(await scheduleResp.json())
      }
    }
    loadClub()
  }, [clubId])

  // 보이는 주의 7일 (월 ~ 일)
  const monday = getThisMonday()
  monday.setDate(monday.getDate() + weekOffset * 7)
  const weekDays = []
  for (let i = 0; i < 7; i++) {
    const day = new Date(monday)
    day.setDate(monday.getDate() + i)
    weekDays.push(day)
  }
  const todayValue = toDateValue(new Date())

  // 제목 줄의 월: 첫날과 끝날의 월이 다르면 "12월 ~ 1월"
  const firstMonth = weekDays[0].getMonth() + 1
  const lastMonth = weekDays[6].getMonth() + 1
  const monthText = firstMonth === lastMonth ? firstMonth + '월' : firstMonth + '월 ~ ' + lastMonth + '월'

  // [추가]2026.12.26권성애 날짜를 고르면 남아 있던 "날짜를 골라 주세요" 같은 오류 글자를 지움
  function handleSelectDate(value) {
    setScheduleDate(value)
    setMessage('')
  }

  // [추가]2026.12.26권성애 고른 날짜 + 시간과 같은 일정 찾기 (없으면 undefined)
  //   서버 시간은 '07:00:00', 화면 입력은 '07:00' → 앞 5글자(시:분)로 비교
  function findSameTimeSchedule() {
    return upcomingSchedules.find((s) => s.scheduleDate === scheduleDate && s.startTime.slice(0, 5) === startTime)
  }

  async function handleSubmit(event) {
    event.preventDefault()
    if (scheduleDate === '') {
      setMessage('날짜를 골라 주세요')
      return
    }
    // 오늘 날짜인데 이미 지난 시간이면 보내기 전에 막기 (서버도 한 번 더 확인 → 400)
    const now = new Date()
    const nowTime = String(now.getHours()).padStart(2, '0') + ':' + String(now.getMinutes()).padStart(2, '0')
    if (scheduleDate === toDateValue(now) && startTime < nowTime) {
      setMessage('이미 지난 시간이에요. 시간을 다시 골라 주세요')
      return
    }
    if (place.trim() === '') {
      setMessage('장소를 입력해 주세요')
      return
    }
    // [추가]2026.12.26권성애 같은 날짜 · 시간 일정이 있으면 한 번 묻기 (취소하면 그대로 고칠 수 있게)
    const same = findSameTimeSchedule()
    if (same && !window.confirm(dateLabel(scheduleDate) + ' ' + timeLabel(startTime) + '에 이미 일정이 있어요 (' + same.place + '). 그래도 만들까요?')) {
      return
    }
    setBusy(true)
    setMessage('')
    try {
      const resp = await fetch('/api/club/' + clubId + '/schedule', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ scheduleDate, startTime, place: place.trim(), memo }),
      })
      if (resp.status === 400) {
        throw new Error('지난 시간이거나 입력값이 맞지 않아요. 날짜 · 시간 · 장소를 확인해 주세요')
      }
      if (!resp.ok) {
        throw new Error('일정을 만들지 못했어요 (' + resp.status + ')')
      }
      // replace: 뒤로 가기를 눌러도 만들기 화면으로 돌아오지 않게
      navigate('/club/' + clubId, { replace: true })
    } catch (e) {
      setMessage(e.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="page page-left">
      <div className="topbar">
        <Link to={'/club/' + clubId} className="back-link">‹ {club ? club.name : '모임'}</Link>
        <h1 className="page-title">일정 만들기</h1>
        {/* [추가]2026.12.26권성애 홈으로 바로 (제목 줄 오른쪽) */}
        <Link to="/" className="home-link">홈</Link>
      </div>

      <form onSubmit={handleSubmit}>
        <div className="field">
          {/* 날짜 제목 줄: 월 + ‹ › */}
          <div className="week-head">
            <span className="field-label week-month">날짜 · {monthText}</span>
            <button type="button" className="week-move" disabled={weekOffset === 0} onClick={() => setWeekOffset(weekOffset - 1)}>
              ‹
            </button>
            <button type="button" className="week-move" onClick={() => setWeekOffset(weekOffset + 1)}>
              ›
            </button>
          </div>

          <div className="week-row">
            {weekDays.map((day) => {
              const value = toDateValue(day)
              // 오늘보다 앞 날짜는 못 고름 (문자열 'YYYY-MM-DD' 는 글자 비교 = 날짜 비교)
              const disabled = value < todayValue
              const regular = club && club.regularDays.includes(dayValueOf(day))
              let className = 'week-day'
              if (value === scheduleDate) {
                className += ' week-day-selected'
              }
              return (
                <button type="button" key={value} className={className} disabled={disabled} onClick={() => handleSelectDate(value)}>
                  <span className="week-day-name">{weekLabelOf(day)}</span>
                  {/* 월이 바뀌는 1일만 "1/1", 나머지는 숫자만 */}
                  <span className="week-day-number">{day.getDate() === 1 ? day.getMonth() + 1 + '/1' : day.getDate()}</span>
                  {/* 정기 요일 점 (없는 날은 빈 자리로 높이 맞춤) */}
                  <span className={regular ? 'week-dot' : 'week-dot week-dot-empty'}></span>
                </button>
              )
            })}
          </div>
          {/* [추가]2026.12.26권성애 정기 요일이 없는 모임이면 점 안내를 숨김 */}
          {club && club.regularDays.length > 0 && <p className="hint hint-left">점 = 모임의 정기 요일이에요</p>}
        </div>

        <label className="field">
          {/* 휴대폰은 시간 고르는 창이 뜸. 아래에 오전 · 오후로 다시 보여 줌 */}
          <span className="field-label">시간 · {timeLabel(startTime)}</span>
          <input type="time" className="input" value={startTime} required onChange={(e) => setStartTime(e.target.value)} />
        </label>

        <label className="field">
          <span className="field-label">장소 (50자까지)</span>
          <input className="input" value={place} maxLength={50} placeholder="예) 가야공원 정문 앞" onChange={(e) => setPlace(e.target.value)} />
        </label>

        <label className="field">
          <span className="field-label">메모 (선택, 100자까지)</span>
          <input className="input" value={memo} maxLength={100} placeholder="예) 비 오면 취소해요" onChange={(e) => setMemo(e.target.value)} />
        </label>

        {/* 고른 내용 한 줄 확인 */}
        {scheduleDate && (
          <p className="schedule-preview">
            {dateLabel(scheduleDate)} {timeLabel(startTime)} {place.trim() && '· ' + place.trim()}
          </p>
        )}

        {message && <p className="error">{message}</p>}

        <button type="submit" className="button button-primary" disabled={busy || !club}>
          {busy ? '만드는 중…' : '일정 만들기'}
        </button>
      </form>
    </main>
  )
}
