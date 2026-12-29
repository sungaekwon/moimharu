// =====================================================================
// AdminFeedbackPage.jsx : 운영 탭 의견 자세히 (주소 /admin/feedback/:feedbackId, 운영자만)
// [추가]2026.12.29권성애 20-②
//   GET   /api/admin/feedback/{id} — 글 전체 · 닉네임 · 사진 · 상태 · 답
//   PATCH /api/admin/feedback/{id} — {"status","adminReply"} → 204 → 목록(같은 상태 칩)으로
//   보낸 사람에게 알림은 안 보냄 (답은 그 사람의 "내가 보낸 의견"에서 보임)
// =====================================================================
import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import TabBar from '../TabBar.jsx'
import ImageViewer from '../ImageViewer.jsx'
// [추가]2026.12.29권성애 못 불러오면 오류 화면
import ErrorPage, { errorFromResponse, OFFLINE_ERROR } from './ErrorPage.jsx'
import { FEEDBACK_STATUSES, FEEDBACK_STATUS_LABEL, FEEDBACK_CATEGORY_LABEL, FEEDBACK_SCREEN_LABEL, shortDateTime } from '../feedbackLabel.js'

export default function AdminFeedbackPage() {
  const { feedbackId } = useParams()
  const navigate = useNavigate()
  const [feedback, setFeedback] = useState(null)
  const [status, setStatus] = useState('RECEIVED')
  const [reply, setReply] = useState('')
  const [viewImage, setViewImage] = useState(false)
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  // [추가]2026.12.29권성애 못 불러왔을 때 오류 화면 정보
  const [error, setError] = useState(null)

  useEffect(() => {
    async function load() {
      // [추가]2026.12.29권성애 글자 → 오류 화면
      let resp
      try {
        resp = await fetch('/api/admin/feedback/' + feedbackId)
      } catch {
        setError(OFFLINE_ERROR)
        return
      }
      if (!resp.ok) {
        setError(errorFromResponse(resp, { 404: { title: '없는 의견이에요', sub: '번호가 틀렸거나 지워졌어요' } }))
        return
      }
      const data = await resp.json()
      setFeedback(data)
      setStatus(data.status)
      setReply(data.adminReply || '')
    }
    load()
  }, [feedbackId])

  async function handleSave() {
    setBusy(true)
    try {
      const resp = await fetch('/api/admin/feedback/' + feedbackId, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ status, adminReply: reply }),
      })
      if (!resp.ok) {
        setMessage('저장하지 못했어요 (' + resp.status + ')')
        return
      }
      // 저장한 상태의 칩으로 돌아감 (그 칸에서 방금 것을 볼 수 있게)
      navigate('/admin?status=' + status, { replace: true })
    } finally {
      setBusy(false)
    }
  }

  const imageSrc = '/api/feedback/' + feedbackId + '/image'

  // [추가]2026.12.29권성애 못 불러왔으면 오류 화면
  if (error) {
    return <ErrorPage {...error} />
  }

  return (
    <main className="page page-left page-tab">
      <div className="topbar">
        <Link to={'/admin?status=' + (feedback ? feedback.status : 'RECEIVED')} className="back-link">‹ 운영</Link>
        <h1 className="page-title">의견 자세히</h1>
      </div>

      {message && <p className="error">{message}</p>}

      {feedback && (
        <>
          <div className="card card-left feedback-card feedback-detail">
            <div>
              <span className="badge feedback-badge">{FEEDBACK_CATEGORY_LABEL[feedback.category]}</span>
              <span className="feedback-meta feedback-detail-meta">
                {feedback.nickname} · {FEEDBACK_SCREEN_LABEL[feedback.screen]} · {shortDateTime(feedback.createdAt)}
              </span>
            </div>
            <p className="feedback-content">{feedback.content}</p>
            {feedback.hasImage && (
              <button type="button" className="feedback-detail-image" onClick={() => setViewImage(true)} aria-label="사진 크게 보기">
                <img src={imageSrc} alt="첨부 사진" />
              </button>
            )}
          </div>

          <div className="field">
            <span className="field-label">상태</span>
            <div className="chips">
              {FEEDBACK_STATUSES.map((s) => (
                <button type="button" key={s} className={status === s ? 'chip chip-selected' : 'chip'} onClick={() => setStatus(s)}>
                  {FEEDBACK_STATUS_LABEL[s]}
                </button>
              ))}
            </div>
          </div>

          <label className="field">
            <span className="field-label">답 (선택 · 사용자 목록에 보임) <span className="feedback-count">{reply.length} / 500</span></span>
            <textarea className="input textarea" value={reply} maxLength={500}
              placeholder="예) 1.05 업데이트에서 넣었어요" onChange={(e) => setReply(e.target.value)} />
          </label>

          <button type="button" className="button button-primary" onClick={handleSave} disabled={busy}>
            {busy ? '저장 중…' : '저장'}
          </button>
        </>
      )}

      {viewImage && <ImageViewer src={imageSrc} onClose={() => setViewImage(false)} />}
      <TabBar />
    </main>
  )
}
