// =====================================================================
// ClubDetailPage.jsx : 07 모임 상세 — 기본 (주소 /club/모임번호)
// [추가]2026.12.25권성애
//   GET /api/club/{clubId} — 403 멤버 아님 / 404 모임 없음
//   다가오는 일정 · 참석은 10번
// [추가]2026.12.25권성애 06-1 모임장에게 초대 링크 칸 — 링크 글자 + [링크 복사] + (휴대폰만) [공유하기] + [다시 만들기]
// =====================================================================
import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { typeLabel, daysLabel } from '../clubLabel.js'

export default function ClubDetailPage() {
  // 주소 /club/3 의 3
  const { clubId } = useParams()
  const [club, setClub] = useState(null)
  const [message, setMessage] = useState('불러오는 중…')
  // [추가]2026.12.25권성애 초대 버튼 아래 안내 글자 (복사했어요 등)
  const [inviteMessage, setInviteMessage] = useState('')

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

  // [추가]2026.12.25권성애 [공유하기]는 휴대폰에서만 — navigator.share 는 PC 크롬에도 있어서 휴대폰 이름(userAgent)도 같이 봄
  const canShare = !!navigator.share && /Android|iPhone|iPad/i.test(navigator.userAgent)

  // [추가]2026.12.25권성애 초대 링크 주소 (모임장일 때만 inviteCode 가 옴)
  const inviteUrl = club && club.inviteCode ? window.location.origin + '/invite/' + club.inviteCode : ''

  // [추가]2026.12.25권성애 [링크 복사] — 공유 창 없이 클립보드에 바로
  //   클립보드가 막혀 있으면(오래된 브라우저 등) 링크 글자를 선택해 두고 Ctrl+C 안내
  async function handleCopyInvite() {
    try {
      await navigator.clipboard.writeText(inviteUrl)
      setInviteMessage('초대 링크를 복사했어요. 카톡 등에 붙여 넣어 보내 주세요')
    } catch (e) {
      document.getElementById('invite-url').select()
      setInviteMessage('링크를 선택해 두었어요. Ctrl+C(휴대폰은 길게 눌러 복사)로 복사해 주세요')
    }
  }

  // [추가]2026.12.25권성애 [공유하기] (휴대폰) — 휴대폰 공유 창(카톡 · 문자 등)
  async function handleShareInvite() {
    try {
      await navigator.share({ title: 'moim-haru 모임 초대', text: club.name + ' 모임에 초대해요', url: inviteUrl })
      setInviteMessage('')
    } catch (e) {
      // 공유 창을 그냥 닫으면 AbortError — 오류로 보지 않음
      if (e.name !== 'AbortError') {
        setInviteMessage('공유하지 못했어요. [링크 복사]로 보내 주세요')
      }
    }
  }

  // [추가]2026.12.25권성애 초대 링크 다시 만들기 — 옛 링크는 더 이상 가입 안 됨
  async function handleRenewInvite() {
    if (!window.confirm('새 링크를 만들면 지금까지 보낸 링크로는 가입할 수 없어요. 바꿀까요?')) {
      return
    }
    const resp = await fetch('/api/club/' + clubId + '/invite-code', { method: 'POST' })
    if (!resp.ok) {
      setInviteMessage('바꾸지 못했어요 (' + resp.status + ')')
      return
    }
    const data = await resp.json()
    // 화면의 club 안 inviteCode 만 새 값으로
    setClub({ ...club, inviteCode: data.inviteCode })
    setInviteMessage('새 초대 링크를 만들었어요')
  }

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

          {/* [추가]2026.12.25권성애 초대 코드는 모임장에게만 옴 → 모임장에게만 초대 버튼 */}
          {club.inviteCode && (
            // [추가]2026.12.25권성애 우리가 그린 초대 링크 칸 (PC 에서도 윈도우 공유 창 없이)
            <div className="card card-left invite-box">
              <div className="field-label">초대 링크</div>
              {/* readOnly: 고칠 수는 없고 선택 · 복사만 / 누르면 전체 선택 */}
              <input id="invite-url" className="input invite-url" value={inviteUrl} readOnly onFocus={(e) => e.target.select()} />
              <div className="invite-buttons">
                <button className="button button-primary" onClick={handleCopyInvite}>
                  링크 복사
                </button>
                {canShare && (
                  <button className="button" onClick={handleShareInvite}>
                    공유하기
                  </button>
                )}
              </div>
              <button className="button button-text" onClick={handleRenewInvite}>
                초대 링크 다시 만들기
              </button>
              {inviteMessage && <p className="hint">{inviteMessage}</p>}
            </div>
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
