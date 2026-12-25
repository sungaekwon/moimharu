// =====================================================================
// ClubDetailPage.jsx : 07 모임 상세 — 기본 (주소 /club/모임번호)
// [추가]2026.12.25권성애
//   GET /api/club/{clubId} — 403 멤버 아님 / 404 모임 없음
//   다가오는 일정 · 참석은 10번, 초대 링크 버튼은 9번에서 추가
// =====================================================================
import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { typeLabel, daysLabel } from '../clubLabel.js'

export default function ClubDetailPage() {
  // 주소 /club/3 의 3
  const { clubId } = useParams()
  const [club, setClub] = useState(null)
  const [message, setMessage] = useState('불러오는 중…')

  useEffect(() => {
    async function loadClub() {
      try {
        const resp = await fetch('/api/club/' + clubId)
        if (resp.status === 403) {
          throw new Error('이 모임의 멤버만 볼 수 있어요')
        }
        if (resp.status === 404) {
          throw new Error('없는 모임이에요')
        }
        if (!resp.ok) {
          throw new Error('모임을 불러오지 못했어요 (' + resp.status + ')')
        }
        setClub(await resp.json())
        setMessage('')
      } catch (e) {
        setMessage(e.message)
      }
    }
    loadClub()
  }, [clubId])

  return (
    <main className="page page-left">
      <div className="topbar">
        <Link to="/club" className="back-link">‹ 내 모임</Link>
        <h1 className="page-title">{club ? club.name : '모임'}</h1>
      </div>

      {message && <p className="message">{message}</p>}

      {club && (
        <>
          <div className="card card-left">
            <div className="club-info">
              {typeLabel(club.clubType)} · {daysLabel(club.regularDays)}
              {club.myRole === 'LEADER' && <span className="badge">모임장</span>}
            </div>
            {club.description && <p className="club-description">{club.description}</p>}
          </div>

          {/* 초대 코드 — 모임장에게만 옴. 9번에서 "초대 링크 복사" 버튼으로 바뀜 */}
          {club.inviteCode && (
            <p className="hint">초대 코드: {club.inviteCode} (초대 링크는 다음 단계에서)</p>
          )}

          <h2 className="section-title">멤버 {club.members.length}명</h2>
          <div className="card card-left">
            {club.members.map((m) => (
              <div key={m.memberId} className="member-row">
                <span>{m.nickname}</span>
                {m.role === 'LEADER' && <span className="badge">모임장</span>}
              </div>
            ))}
          </div>
        </>
      )}
    </main>
  )
}
