// =====================================================================
// FeedbackCard.jsx : 의견 카드 하나 (내가 보낸 의견 · 운영 탭 공통)
// [추가]2026.12.29권성애 20-②
//   왼쪽 = 종류 · 글(2줄까지) · 날짜 · 운영자 답 / 오른쪽 칸(48px) = 맨 위 상태 글자(고정) + 그 아래 사진 썸네일
//   사용자: 카드를 누르면 글 전체 · 답이 펼쳐짐 (onOpen 없음)
//   운영자: 카드를 누르면 onOpen → 자세히 화면 (상태 글자 대신 보낸 사람 닉네임을 아래 줄에)
//   썸네일을 누르면 ImageViewer 로 크게 (카드 누름과 따로)
// =====================================================================
import { useState } from 'react'
import ImageViewer from './ImageViewer.jsx'
import { FEEDBACK_STATUS_LABEL, FEEDBACK_CATEGORY_LABEL, FEEDBACK_SCREEN_LABEL, shortDate } from './feedbackLabel.js'

export default function FeedbackCard({ feedback, admin = false, onOpen }) {
  const [open, setOpen] = useState(false)
  const [viewImage, setViewImage] = useState(false)
  const imageSrc = '/api/feedback/' + feedback.feedbackId + '/image'

  function handleClick() {
    if (onOpen) {
      onOpen(feedback)
    } else {
      setOpen(!open)
    }
  }

  // 썸네일 누름이 카드 누름(펼치기 · 자세히)으로 번지지 않게 stopPropagation
  function handleThumb(e) {
    e.stopPropagation()
    setViewImage(true)
  }

  return (
    <>
      <div className="card card-left feedback-card" role="button" tabIndex={0} onClick={handleClick}
        onKeyDown={(e) => { if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); handleClick() } }}>
        <div className="feedback-body">
          <span className="badge feedback-badge">{FEEDBACK_CATEGORY_LABEL[feedback.category]}</span>
          <p className={open ? 'feedback-content' : 'feedback-content feedback-content-short'}>{feedback.content}</p>
          <p className="feedback-meta">
            {admin && feedback.nickname + ' · '}
            {shortDate(feedback.createdAt)} · {FEEDBACK_SCREEN_LABEL[feedback.screen]}
          </p>
          {feedback.adminReply && (open || admin) && <p className="feedback-reply">운영자: {feedback.adminReply}</p>}
          {feedback.adminReply && !open && !admin && <p className="feedback-meta">답 있음 · 눌러서 보기</p>}
        </div>
        {/* 오른쪽 칸: 상태 글자는 사진이 있든 없든 맨 위 같은 자리 */}
        <div className="feedback-side">
          <span className="feedback-status">{FEEDBACK_STATUS_LABEL[feedback.status]}</span>
          {feedback.hasImage && (
            <button type="button" className="feedback-thumb" onClick={handleThumb} aria-label="사진 크게 보기">
              <img src={imageSrc} alt="" loading="lazy" />
            </button>
          )}
        </div>
      </div>
      {viewImage && <ImageViewer src={imageSrc} onClose={() => setViewImage(false)} />}
    </>
  )
}
