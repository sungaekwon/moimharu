// =====================================================================
// ReviewPage.jsx : 하루 돌아보기 쓰기 · 고치기 (주소 /review?date=2026-12-27, date 가 없으면 오늘)
// [추가]2026.12.27권성애 13번
//   GET /api/daily-review?date=  — 그날 돌아보기 + 할 일 진행 + 쓸 수 있는 날인지(editable)
//   PUT /api/daily-review        — 쓰기 · 고치기 한 번에 → 저장 뒤 홈(그 날짜)으로
//   오늘 · 어제만 쓰고 고침, 그보다 지난 날은 보기만 (서버도 400)
// =====================================================================
import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { MOODS, dateLabel, toDateValue } from '../clubLabel.js'

export default function ReviewPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const reviewDate = new URLSearchParams(location.search).get('date') || toDateValue(new Date())

  const [review, setReview] = useState(null)
  // 고른 기분 ('' = 아직 안 고름) · 메모
  const [mood, setMood] = useState('')
  const [memo, setMemo] = useState('')
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    async function loadReview() {
      const resp = await fetch('/api/daily-review?date=' + reviewDate)
      if (!resp.ok) {
        setMessage('돌아보기를 불러오지 못했어요 (' + resp.status + ')')
        return
      }
      const data = await resp.json()
      setReview(data)
      // 이미 쓴 날이면 칸을 채워 둠 (고치기)
      setMood(data.mood || '')
      setMemo(data.memo || '')
    }
    loadReview()
  }, [reviewDate])

  async function handleSubmit(e) {
    e.preventDefault()
    if (mood === '') {
      setMessage('오늘 기분을 골라 주세요')
      return
    }
    setBusy(true)
    const resp = await fetch('/api/daily-review', {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ reviewDate: reviewDate, mood: mood, memo: memo }),
    })
    setBusy(false)
    // 상태 번호마다 글자를 직접 (스프링 기본 오류 응답에는 이유 글자가 안 들어감)
    if (resp.status === 400) {
      setMessage('돌아보기는 오늘과 어제만 쓰고 고칠 수 있어요')
      return
    }
    if (resp.status === 409) {
      setMessage('이미 저장됐어요. 새로고침해 주세요')
      return
    }
    if (!resp.ok) {
      setMessage('저장하지 못했어요 (' + resp.status + ')')
      return
    }
    // 홈의 그 날짜로 (뒤로 가기를 눌러도 돌아보기 화면으로 안 돌아오게 replace)
    navigate('/?date=' + reviewDate, { replace: true })
  }

  return (
    <main className="page page-left">
      <div className="topbar">
        <Link to={'/?date=' + reviewDate} className="back-link">‹ 홈</Link>
        <h1 className="page-title">{review && review.written ? '돌아보기 고치기' : '하루 돌아보기'}</h1>
      </div>

      {review && (
        <form onSubmit={handleSubmit}>
          <p className="review-date">
            {dateLabel(reviewDate)} · 할 일 {review.doneCount} / {review.totalCount} 완료
          </p>

          {!review.editable && <p className="notice notice-small">돌아보기는 오늘과 어제만 쓰고 고칠 수 있어요</p>}

          <div className="field">
            <span className="field-label">오늘 기분</span>
            <div className="mood-row">
              {MOODS.map((m) => (
                <button
                  type="button"
                  key={m.value}
                  className={mood === m.value ? 'mood-button mood-button-on' : 'mood-button'}
                  disabled={!review.editable}
                  onClick={() => { setMood(m.value); setMessage('') }}
                >
                  {m.label}
                </button>
              ))}
            </div>
          </div>

          <label className="field">
            <span className="field-label">한 줄 메모 (200자, 선택)</span>
            <textarea
              className="input review-memo"
              value={memo}
              maxLength={200}
              disabled={!review.editable}
              placeholder="예) 아침산책 다녀와서 개운했다"
              onChange={(e) => setMemo(e.target.value)}
            />
            <span className="memo-count">{memo.length} / 200</span>
          </label>

          {message && <p className="error">{message}</p>}

          {review.editable && (
            <button type="submit" className="button button-primary" disabled={busy}>
              {busy ? '저장하는 중…' : '저장'}
            </button>
          )}
        </form>
      )}

      {!review && message && <p className="error">{message}</p>}
    </main>
  )
}
