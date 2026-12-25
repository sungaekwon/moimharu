// =====================================================================
// ClubCreatePage.jsx : 05 모임 만들기 (주소 /club/new)
// [추가]2026.12.25권성애
//   POST /api/club → 201 {"clubId": n} → 07 상세(/club/n) 로 이동
//   409 = 같은 이름의 모임이 이미 있음 / 400 = 입력값 오류
// =====================================================================
import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { CLUB_TYPES, DAYS } from '../clubLabel.js'

export default function ClubCreatePage() {
  const navigate = useNavigate()
  const [name, setName] = useState('')
  const [clubType, setClubType] = useState('WORKOUT')
  const [description, setDescription] = useState('')
  // 고른 정기 요일 목록 (예: ['MONDAY', 'WEDNESDAY'])
  const [regularDays, setRegularDays] = useState([])
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)

  // 요일 버튼: 누르면 넣고, 다시 누르면 빼기
  function toggleDay(day) {
    setRegularDays((prev) => (prev.includes(day) ? prev.filter((d) => d !== day) : [...prev, day]))
  }

  async function handleSubmit(event) {
    // 폼 기본 동작(페이지 새로고침) 막기
    event.preventDefault()
    if (name.trim() === '') {
      setMessage('모임 이름을 입력해 주세요')
      return
    }
    setBusy(true)
    setMessage('')
    try {
      const resp = await fetch('/api/club', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name: name.trim(), clubType, description, regularDays }),
      })
      if (resp.status === 409) {
        throw new Error('이미 같은 이름의 모임이 있어요. 다른 이름으로 해 주세요')
      }
      if (!resp.ok) {
        throw new Error('모임을 만들지 못했어요 (' + resp.status + '). 입력값을 확인해 주세요')
      }
      const data = await resp.json()
      // replace: 뒤로 가기를 눌러도 만들기 화면으로 돌아오지 않게
      navigate('/club/' + data.clubId, { replace: true })
    } catch (e) {
      setMessage(e.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="page page-left">
      <div className="topbar">
        <Link to="/club" className="back-link">‹ 내 모임</Link>
        <h1 className="page-title">모임 만들기</h1>
      </div>

      <form onSubmit={handleSubmit}>
        <label className="field">
          <span className="field-label">모임 이름 (30자까지)</span>
          <input className="input" value={name} maxLength={30} placeholder="예) 아침 산책" onChange={(e) => setName(e.target.value)} />
        </label>

        <div className="field">
          <span className="field-label">종류</span>
          <div className="chips">
            {CLUB_TYPES.map((t) => (
              <button type="button" key={t.value} className={clubType === t.value ? 'chip chip-selected' : 'chip'} onClick={() => setClubType(t.value)}>
                {t.label}
              </button>
            ))}
          </div>
        </div>

        <label className="field">
          <span className="field-label">소개 (선택, 200자까지)</span>
          <textarea className="input textarea" value={description} maxLength={200} placeholder="예) 매주 아침 7시 정문 앞에서 만나요" onChange={(e) => setDescription(e.target.value)} />
        </label>

        <div className="field">
          <span className="field-label">정기 요일 (선택)</span>
          <div className="day-row">
            {DAYS.map((d) => (
              <button type="button" key={d.value} className={regularDays.includes(d.value) ? 'day-button day-selected' : 'day-button'} onClick={() => toggleDay(d.value)}>
                {d.label}
              </button>
            ))}
          </div>
        </div>

        {message && <p className="error">{message}</p>}

        <button type="submit" className="button button-primary" disabled={busy}>
          {busy ? '만드는 중…' : '모임 만들기'}
        </button>
      </form>
    </main>
  )
}
