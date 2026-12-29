// =====================================================================
// InvitePage.jsx : 06-2 초대 화면 (주소 /invite/초대코드)
// [추가]2026.12.25권성애
//   로그인 전에도 보임: GET /api/invite/{코드} 는 로그인 없이 허용 (SecurityConfig)
//   로그인 안 했으면 → 코드를 sessionStorage 에 적어 두고 카카오 로그인 → 로그인 뒤 App 이 이 화면으로 다시 보냄
//   로그인 했으면   → [가입하기] POST /api/invite/{코드}/join → 07 상세로
// =====================================================================
import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
// [추가]2026.12.29권성애 초대 정보를 못 불러오면 오류 화면
import ErrorPage, { errorFromResponse, OFFLINE_ERROR } from './ErrorPage.jsx'
import { typeLabel, daysLabel } from '../clubLabel.js'
// [추가]2026.12.25권성애 로그인 버튼 3개
import LoginButtons from '../LoginButtons.jsx'

// member : App 에서 받은 로그인 정보 (null = 로그인 안 함)
export default function InvitePage({ member }) {
  const { inviteCode } = useParams()
  const navigate = useNavigate()
  const [club, setClub] = useState(null)
  const [message, setMessage] = useState('불러오는 중…')
  const [busy, setBusy] = useState(false)
  // [추가]2026.12.29권성애 초대 정보를 못 불러왔을 때 오류 화면 정보
  const [error, setError] = useState(null)

  useEffect(() => {
    async function loadInvite() {
      // [추가]2026.12.29권성애 글자 한 줄 → 오류 화면 (404 = 링크가 틀림)
      let resp
      try {
        resp = await fetch('/api/invite/' + inviteCode)
      } catch {
        setError(OFFLINE_ERROR)
        return
      }
      if (!resp.ok) {
        setError(errorFromResponse(resp, {
          404: { title: '초대 링크가 맞지 않아요', sub: '링크가 바뀌었을 수 있어요. 모임장에게 새 링크를 받아 주세요' },
        }))
        return
      }
      setClub(await resp.json())
      setMessage('')
    }
    loadInvite()
  }, [inviteCode])

  // 로그인 안 한 사람: 로그인 버튼을 누르면 이동하기 전에 초대 코드를 잠깐 적어 둠
  // [추가]2026.12.25권성애 카카오로 바로 가던 것 → LoginButtons 의 onBeforeLogin 으로
  function rememberInvite() {
    sessionStorage.setItem('pendingInviteCode', inviteCode)
  }

  // 로그인 한 사람: 가입
  async function handleJoin() {
    setBusy(true)
    try {
      const resp = await fetch('/api/invite/' + inviteCode + '/join', { method: 'POST' })
      if (!resp.ok) {
        throw new Error('가입하지 못했어요 (' + resp.status + ')')
      }
      const data = await resp.json()
      // replace: 뒤로 가기를 눌러도 초대 화면으로 돌아오지 않게
      navigate('/club/' + data.clubId, { replace: true })
    } catch (e) {
      setMessage(e.message)
      setBusy(false)
    }
  }

  // [추가]2026.12.29권성애 초대 정보를 못 불러왔으면 오류 화면
  if (error) {
    return <ErrorPage {...error} />
  }

  return (
    <main className="page">
      <img className="logo" src="/icon-192.png" alt="" />
      <p className="subtitle">모임에 초대받았어요</p>

      {message && <p className="message">{message}</p>}

      {club && (
        <>
          <div className="card card-left">
            <div className="club-name">{club.name}</div>
            <div className="club-info">
              {typeLabel(club.clubType)} · {club.memberCount}명 · {daysLabel(club.regularDays)}
            </div>
            <div className="club-info">모임장 {club.leaderNickname}</div>
            {club.description && <p className="club-description">{club.description}</p>}
          </div>

          {member === null ? (
            // [추가]2026.12.25권성애 버튼 3개 중 하나로 로그인 → 돌아오면 이 화면에서 [가입하기]
            <>
              <p className="hint">로그인하면 가입할 수 있어요</p>
              <LoginButtons onBeforeLogin={rememberInvite} />
            </>
          ) : (
            <button className="button button-primary" onClick={handleJoin} disabled={busy}>
              {busy ? '가입하는 중…' : '가입하기'}
            </button>
          )}
        </>
      )}
    </main>
  )
}
