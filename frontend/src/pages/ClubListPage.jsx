// =====================================================================
// ClubListPage.jsx : 04 내 모임 목록 (주소 /club)
// [추가]2026.12.25권성애
//   종류 칩을 누르면 GET /api/club?type=종류 로 다시 불러옴 (전체 = type 없이)
//   [추가]2026.12.27권성애 13번 아래 탭 바 (홈 · 모임 · 기록) — 탭 바에 홈이 있어 제목 줄 "‹ 홈"은 뺌
// =====================================================================
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { CLUB_TYPES, typeLabel, daysLabel } from '../clubLabel.js'
// [추가]2026.12.27권성애 아래 탭 바
import TabBar from '../TabBar.jsx'

export default function ClubListPage() {
  // 선택한 종류 ('' = 전체)
  const [type, setType] = useState('')
  const [clubs, setClubs] = useState([])
  const [message, setMessage] = useState('불러오는 중…')

  // 종류가 바뀔 때마다 목록 다시 불러오기
  useEffect(() => {
    async function loadClubs() {
      try {
        const url = type ? '/api/club?type=' + type : '/api/club'
        const resp = await fetch(url)
        if (!resp.ok) {
          throw new Error('모임 목록을 불러오지 못했어요 (' + resp.status + ')')
        }
        const data = await resp.json()
        setClubs(data)
        setMessage(data.length === 0 ? '아직 모임이 없어요. 첫 모임을 만들어 보세요' : '')
      } catch (e) {
        setMessage(e.message)
      }
    }
    loadClubs()
  }, [type])

  return (
    // [추가]2026.12.27권성애 page-tab = 아래 탭 바 여백
    <main className="page page-left page-tab">
      <div className="topbar">
        <h1 className="page-title">내 모임</h1>
      </div>

      {/* 종류 칩: 전체 + 6가지 */}
      <div className="chips">
        <button className={type === '' ? 'chip chip-selected' : 'chip'} onClick={() => setType('')}>
          전체
        </button>
        {CLUB_TYPES.map((t) => (
          <button key={t.value} className={type === t.value ? 'chip chip-selected' : 'chip'} onClick={() => setType(t.value)}>
            {t.label}
          </button>
        ))}
      </div>

      {message && <p className="message">{message}</p>}

      {/* 모임 카드 — 누르면 07 상세 */}
      {clubs.map((club) => (
        <Link key={club.clubId} to={'/club/' + club.clubId} className="club-card">
          <div className="club-card-top">
            <span className="club-name">{club.name}</span>
            {club.myRole === 'LEADER' && <span className="badge">모임장</span>}
          </div>
          <div className="club-info">
            {typeLabel(club.clubType)} · {club.memberCount}명 · {daysLabel(club.regularDays)}
          </div>
        </Link>
      ))}

      <Link to="/club/new" className="button button-primary button-link">
        + 모임 만들기
      </Link>
      {/* [추가]2026.12.27권성애 아래 탭 바 */}
      <TabBar />
    </main>
  )
}
