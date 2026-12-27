// =====================================================================
// RecordPage.jsx : 내 기록 (주소 /record?month=2026-12, month 가 없으면 이번 달)
// [추가]2026.12.27권성애 13번
//   GET /api/record?month=        — 이번 달 요약 + 1일 ~ 말일 (완료율 · 돌아보기 쓴 날)
//   GET /api/record/day?date=     — 날짜를 누르면 그날 할 일 · 돌아보기 · 참석한 모임
//   ‹ › 는 한 달씩 (가입한 달 ~ 이번 달). 주 단위 보기는 홈 한 주 7칸이 맡음
//   [추가]2026.12.27권성애 › 는 할 일을 미리 적은 마지막 달까지 (lastMonth)
//     요약 3칸 + 기분 줄을 한 상자로, 달력 아래 오른쪽에 범례
//     앞으로의 날: 달력 칸에 할 일 개수 · 누르면 미리 적은 할 일 + 참석 예정 모임 (돌아보기 칸은 숨김)
//     앞으로의 달: 요약은 "—", 기분 줄은 숨김
// =====================================================================
import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import TabBar from '../TabBar.jsx'
import { dateLabel, moodLabel, slotLabel, timeLabel, toDateValue, fromDateValue } from '../clubLabel.js'
// [추가]2026.12.27권성애 기분 줄 (5개 순서)
import { MOODS } from '../clubLabel.js'

// 달력 맨 위 줄 (월요일부터 — 홈 한 주 7칸과 같게)
const WEEK_HEAD = ['월', '화', '수', '목', '금', '토', '일']

// Date → '2026-12'
function toMonthValue(date) {
  return date.getFullYear() + '-' + String(date.getMonth() + 1).padStart(2, '0')
}

export default function RecordPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const todayValue = toDateValue(new Date())
  const thisMonth = toMonthValue(new Date())
  const month = new URLSearchParams(location.search).get('month') || thisMonth

  const [record, setRecord] = useState(null)
  // 고른 날짜 ('' = 안 고름) · 그날 상세
  const [selectedDate, setSelectedDate] = useState('')
  const [day, setDay] = useState(null)
  const [message, setMessage] = useState('')

  // 달이 바뀌면 다시 불러오기 — 이번 달이면 오늘을 골라 둠
  useEffect(() => {
    async function loadMonth() {
      const resp = await fetch('/api/record?month=' + month)
      if (!resp.ok) {
        setMessage('기록을 불러오지 못했어요 (' + resp.status + ')')
        return
      }
      setRecord(await resp.json())
      setSelectedDate(month === thisMonth ? todayValue : '')
    }
    loadMonth()
  }, [month])

  // 고른 날짜가 바뀌면 그날 상세
  useEffect(() => {
    if (selectedDate === '') {
      setDay(null)
      return
    }
    async function loadDay() {
      const resp = await fetch('/api/record/day?date=' + selectedDate)
      if (!resp.ok) {
        setMessage('그날 기록을 불러오지 못했어요 (' + resp.status + ')')
        return
      }
      setDay(await resp.json())
    }
    loadDay()
  }, [selectedDate])

  // ‹ › : 한 달 앞 · 뒤
  function moveMonth(diff) {
    const [y, mo] = month.split('-').map(Number)
    navigate('/record?month=' + toMonthValue(new Date(y, mo - 1 + diff, 1)), { replace: true })
  }

  // 1일이 무슨 요일인지만큼 앞에 빈칸 (월요일 = 0칸)
  const blanks = record ? (fromDateValue(record.days[0].date).getDay() + 6) % 7 : 0
  // 돌아보기는 오늘 · 어제만 쓰고 고침 (서버와 같은 규칙)
  const yesterday = new Date()
  yesterday.setDate(yesterday.getDate() - 1)
  const canWrite = selectedDate === todayValue || selectedDate === toDateValue(yesterday)
  const [year, monthNumber] = month.split('-').map(Number)
  // [추가]2026.12.27권성애 앞으로의 달 (요약 "—") · 고른 날이 앞으로의 날인지 ('YYYY-MM' · 'YYYY-MM-DD' 글자 비교 = 날짜 비교)
  const isFutureMonth = month > thisMonth
  const isFutureDay = day !== null && day.date > todayValue
  // [추가]2026.12.27권성애 기분 줄: 쓴 기분만 "좋음 1 · 보통 1"
  const moodText = record
    ? MOODS.filter((m) => record.moodCount[m.value] > 0).map((m) => m.label + ' ' + record.moodCount[m.value]).join(' · ')
    : ''

  return (
    <main className="page page-left page-tab">
      <div className="week-head">
        <h1 className="page-title week-month">내 기록</h1>
        <button type="button" className="week-move" disabled={!record || month <= record.firstMonth} onClick={() => moveMonth(-1)}>‹</button>
        <span className="record-month">{year}년 {monthNumber}월</span>
        {/* [추가]2026.12.27권성애 이번 달 → 할 일을 적은 마지막 달(lastMonth)까지 */}
        <button type="button" className="week-move" disabled={!record || month >= record.lastMonth} onClick={() => moveMonth(1)}>›</button>
      </div>

      {message && <p className="error">{message}</p>}

      {record && (
        <>
          {/* [추가]2026.12.27권성애 이번 달 요약 (오늘까지) + 기분 줄을 한 상자로 — 앞으로의 달은 "—" */}
          <div className="record-summary-box">
            <div className="record-summary">
              <div className="record-summary-item">할 일 완료<b>{isFutureMonth ? '—' : record.doneRate + '%'}</b></div>
              <div className="record-summary-item">돌아보기<b>{isFutureMonth ? '—' : record.reviewCount + '일'}</b></div>
              <div className="record-summary-item">모임 참석<b>{isFutureMonth ? '—' : record.attendCount + '회'}</b></div>
            </div>
            {!isFutureMonth && <p className="record-mood">기분 · {moodText || '아직 기록이 없어요'}</p>}
          </div>

          {/* 월 달력 — 숫자 = 완료율 %, 점 = 돌아보기 쓴 날, [추가]2026.12.27권성애 앞으로의 날 = 할 일 개수 */}
          <div className="calendar">
            {WEEK_HEAD.map((w) => (
              <div key={w} className="calendar-head">{w}</div>
            ))}
            {Array.from({ length: blanks }).map((_, i) => (
              <div key={'blank' + i}></div>
            ))}
            {record.days.map((d) => {
              const isFuture = d.date > todayValue
              let className = 'calendar-day'
              if (d.date === selectedDate) {
                className += ' calendar-day-selected'
              } else if (d.date === todayValue) {
                className += ' calendar-day-today'
              }
              return (
                // [추가]2026.12.27권성애 앞으로의 날도 누를 수 있음 (미리 적은 할 일 보기) — disabled 삭제
                <button type="button" key={d.date} className={className} onClick={() => setSelectedDate(d.date)}>
                  <span className="calendar-number">{fromDateValue(d.date).getDate()}</span>
                  {/* 할 일이 있는 날만: 지난 날 · 오늘 = %, [추가]2026.12.27권성애 앞으로의 날 = 개수 */}
                  <span className="calendar-rate">
                    {d.totalCount === 0 ? '' : isFuture ? d.totalCount + '개' : Math.round((d.doneCount / d.totalCount) * 100) + '%'}
                  </span>
                  <span className={d.mood ? 'week-dot' : 'week-dot week-dot-empty'}></span>
                </button>
              )
            })}
          </div>
          {/* [추가]2026.12.27권성애 안내 문구 대신 달력 아래 오른쪽 범례 */}
          <p className="calendar-legend">% 완료율 · ● 돌아보기 · 개 미리 적은 할 일</p>

          {/* 그날 상세 */}
          {day && (
            <div className="card card-left record-day">
              <div className="task-card-head">
                <span className="task-card-title">{dateLabel(day.date)}</span>
                {/* [추가]2026.12.27권성애 앞으로의 날은 체크가 없으니 개수만 */}
                <span className="task-card-count">
                  {isFutureDay ? '할 일 ' + day.totalCount + '개' : '할 일 ' + day.doneCount + ' / ' + day.totalCount + ' 완료'}
                </span>
              </div>

              {/* [추가]2026.12.27권성애 돌아보기 칸은 지난 날 · 오늘만 */}
              {!isFutureDay && (
                <>

              {/* [추가]2026.12.27권성애 쓸 수 있는 날이면 기간 안내를 이름 옆에 */}
              <div className="slot-label">돌아보기{canWrite && ' · 오늘 · 어제만 쓰고 고칠 수 있어요'}</div>
              {day.mood && (
                <p className="record-review"><b>{moodLabel(day.mood)}</b>{day.memo && ' · ' + day.memo}</p>
              )}
              {/* [추가]2026.12.27권성애 안 쓴 날은 "아직 안 썼어요" 대신 그 자리에 바로 "돌아보기 쓰기 ›" */}
              {canWrite && (
                <Link to={'/review?date=' + day.date} className="record-link">{day.mood ? '돌아보기 고치기 ›' : '돌아보기 쓰기 ›'}</Link>
              )}
              {!day.mood && !canWrite && <p className="empty-text">이날은 돌아보기가 없어요</p>}
                </>
              )}

              {/* [추가]2026.12.27권성애 앞으로의 날은 "미리 적어 둔 할 일" */}
              <div className="slot-label">{isFutureDay ? '할 일 (미리 적어 둔 할 일)' : '할 일'}</div>
              {day.tasks.length === 0 && <p className="empty-text">{isFutureDay ? '적어 둔 할 일이 없어요' : '할 일이 없었어요'}</p>}
              {day.tasks.map((t) => (
                <div key={t.taskId} className="record-task">
                  {t.done ? '✓ ' : '· '}{slotLabel(t.timeSlot)} {t.title}
                  {t.clubName && <span className="club-badge">모임 · {t.clubName}</span>}
                </div>
              ))}

              {/* [추가]2026.12.27권성애 앞으로의 날은 미리 참석을 누른 일정 = "참석 예정" */}
              <div className="slot-label">{isFutureDay ? '참석 예정 모임' : '참석한 모임'}</div>
              {day.schedules.length === 0 && <p className="empty-text">{isFutureDay ? '참석 예정 모임이 없어요' : '참석한 모임이 없어요'}</p>}
              {day.schedules.map((s) => (
                <Link key={s.scheduleId} to={'/club/' + s.clubId} className="tomorrow-item">
                  <b>{s.clubName}</b> · {timeLabel(s.startTime)} · {s.place}
                </Link>
              ))}
            </div>
          )}
        </>
      )}

      <TabBar />
    </main>
  )
}
