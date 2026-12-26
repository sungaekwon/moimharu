// =====================================================================
// TaskCreatePage.jsx : 09 할 일 추가 (주소 /task/new?date=2026-12-27)
// [추가]2026.12.26권성애 12번 하루 할 일
//   GET  /api/club        — 내가 들어간 모임 (모임과 연결 칩, 시간대와 상관없이 전부)
//   POST /api/daily-task  — 201 {"taskId": n} → 홈 그 날짜로 돌아감
//   400 = 지난 날 / 입력값 오류, 403 = 내 모임이 아님
//
//   날짜: 한 주 7칸, 오늘 이후만 (다음 주 계획도 ‹ › 로), 시간대 4개, 모임은 하나만 (기본 "연결 안 함")
// =====================================================================
import { useEffect, useState } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { TIME_SLOTS, dateLabel, toDateValue, fromDateValue, weekLabelOf, getThisMonday } from '../clubLabel.js'

export default function TaskCreatePage() {
  const navigate = useNavigate()
  const location = useLocation()
  const todayValue = toDateValue(new Date())

  // 홈에서 고른 날짜를 이어받음 (지난 날이면 오늘로)
  const queryDate = new URLSearchParams(location.search).get('date')
  const startDate = queryDate && queryDate >= todayValue ? queryDate : todayValue

  const [taskDate, setTaskDate] = useState(startDate)
  const [title, setTitle] = useState('')
  const [timeSlot, setTimeSlot] = useState('MORNING')
  // null = 연결 안 함
  const [clubId, setClubId] = useState(null)
  const [clubs, setClubs] = useState([])
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    async function loadClubs() {
      const resp = await fetch('/api/club')
      if (resp.ok) {
        setClubs(await resp.json())
      }
    }
    loadClubs()
  }, [])

  // 고른 날짜가 들어 있는 주
  const monday = getThisMonday(fromDateValue(taskDate))
  const weekDays = []
  for (let i = 0; i < 7; i++) {
    const day = new Date(monday)
    day.setDate(monday.getDate() + i)
    weekDays.push(day)
  }
  const firstMonth = weekDays[0].getMonth() + 1
  const lastMonth = weekDays[6].getMonth() + 1
  const monthText = firstMonth === lastMonth ? firstMonth + '월' : firstMonth + '월 ~ ' + lastMonth + '월'
  // 이번 주면 ‹ 꺼짐 (지난주로는 갈 필요 없음)
  const isThisWeek = toDateValue(monday) === toDateValue(getThisMonday())

  function moveWeek(days) {
    const date = fromDateValue(taskDate)
    date.setDate(date.getDate() + days)
    const value = toDateValue(date)
    // 지난 날로 넘어가면 오늘로
    setTaskDate(value < todayValue ? todayValue : value)
  }

  async function handleSubmit(event) {
    event.preventDefault()
    if (title.trim() === '') {
      setMessage('할 일을 입력해 주세요')
      return
    }
    setBusy(true)
    setMessage('')
    try {
      const resp = await fetch('/api/daily-task', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ taskDate, title: title.trim(), timeSlot, clubId }),
      })
      if (resp.status === 400) {
        throw new Error('지난 날이거나 입력값이 맞지 않아요')
      }
      if (resp.status === 403) {
        throw new Error('내가 들어간 모임만 연결할 수 있어요')
      }
      if (!resp.ok) {
        throw new Error('할 일을 추가하지 못했어요 (' + resp.status + ')')
      }
      // 홈의 그 날짜로 (뒤로 가기를 눌러도 추가 화면으로 안 돌아오게 replace)
      navigate('/?date=' + taskDate, { replace: true })
    } catch (e) {
      setMessage(e.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="page page-left">
      <div className="topbar">
        <Link to={'/?date=' + taskDate} className="back-link">‹ 홈</Link>
        <h1 className="page-title">할 일 추가</h1>
      </div>

      <form onSubmit={handleSubmit}>
        <div className="field">
          <div className="week-head">
            <span className="field-label week-month">날짜 · {monthText}</span>
            <button type="button" className="week-move" disabled={isThisWeek} onClick={() => moveWeek(-7)}>‹</button>
            <button type="button" className="week-move" onClick={() => moveWeek(7)}>›</button>
          </div>
          <div className="week-row">
            {weekDays.map((day) => {
              const value = toDateValue(day)
              return (
                <button
                  type="button"
                  key={value}
                  className={value === taskDate ? 'week-day week-day-selected' : 'week-day'}
                  disabled={value < todayValue}
                  onClick={() => { setTaskDate(value); setMessage('') }}
                >
                  <span className="week-day-name">{weekLabelOf(day)}</span>
                  <span className="week-day-number">{day.getDate() === 1 ? day.getMonth() + 1 + '/1' : day.getDate()}</span>
                </button>
              )
            })}
          </div>
        </div>

        <label className="field">
          <span className="field-label">할 일 (50자까지)</span>
          <input className="input" value={title} maxLength={50} placeholder="예) 운동하기" onChange={(e) => setTitle(e.target.value)} />
        </label>

        <div className="field">
          <span className="field-label">시간대</span>
          <div className="chips">
            {TIME_SLOTS.map((slot) => (
              <button type="button" key={slot.value} className={timeSlot === slot.value ? 'chip chip-selected' : 'chip'} onClick={() => setTimeSlot(slot.value)}>
                {slot.label}
              </button>
            ))}
          </div>
        </div>

        <div className="field">
          <span className="field-label">모임과 연결 (선택, 하나만)</span>
          <div className="chips">
            <button type="button" className={clubId === null ? 'chip chip-selected' : 'chip'} onClick={() => setClubId(null)}>
              연결 안 함
            </button>
            {/* 내가 들어간 모임 전부 (긴 이름은 … 로 자름 — .chip-club) */}
            {clubs.map((club) => (
              <button
                type="button"
                key={club.clubId}
                className={clubId === club.clubId ? 'chip chip-club chip-selected' : 'chip chip-club'}
                onClick={() => setClubId(club.clubId)}
              >
                {club.name}
              </button>
            ))}
          </div>
        </div>

        {/* 고른 내용 한 줄 확인 */}
        <p className="schedule-preview">{dateLabel(taskDate)} · {TIME_SLOTS.find((s) => s.value === timeSlot).label} {title.trim() && '· ' + title.trim()}</p>

        {message && <p className="error">{message}</p>}

        <button type="submit" className="button button-primary" disabled={busy}>
          {busy ? '추가하는 중…' : '추가'}
        </button>
      </form>
    </main>
  )
}
