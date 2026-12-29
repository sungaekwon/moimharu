// =====================================================================
// AdminPage.jsx : 운영 탭 (주소 /admin, 운영자만 — 탭은 TabBar 가 role 로 숨김, 서버도 403 으로 막음)
// [추가]2026.12.29권성애 20번
//   위: 밑줄 탭 3개 (피드백 · 장애 · 숫자) = 페이지가 바뀜
//   아래: 작은 칩 (접수 · 확인 · 반영 · 안 함) = 목록만 걸러짐 (A안)
//   GET /api/admin/feedback?status=RECEIVED&page=0&size=20 — {"counts", "items", "hasNext"}
// [추가]2026.12.29권성애 20-② 20개씩 [더 보기] · 카드를 누르면 자세히(/admin/feedback/{id}) · 장애 = 21번 · 숫자 = 22번
// =====================================================================
import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import TabBar from '../TabBar.jsx'
import FeedbackCard from '../FeedbackCard.jsx'
import { FEEDBACK_STATUSES, FEEDBACK_STATUS_LABEL } from '../feedbackLabel.js'

const SECTIONS = [
  { value: 'feedback', label: '피드백' },
  { value: 'incident', label: '장애' },
  { value: 'stat', label: '숫자' },
]
const PAGE_SIZE = 20

export default function AdminPage() {
  const navigate = useNavigate()
  // [추가]2026.12.29권성애 20-② 고른 상태를 주소(?status=)에 둠 → 자세히에서 돌아와도 같은 칩
  const [searchParams, setSearchParams] = useSearchParams()
  const status = searchParams.get('status') || 'RECEIVED'
  const [section, setSection] = useState('feedback')
  const [counts, setCounts] = useState(null)
  const [items, setItems] = useState([])
  const [nextPage, setNextPage] = useState(0)
  const [hasNext, setHasNext] = useState(false)
  const [message, setMessage] = useState('')

  // page 쪽을 불러옴 — 0 이면 새로, 아니면 뒤에 이어 붙임
  async function load(page) {
    const resp = await fetch('/api/admin/feedback?status=' + status + '&page=' + page + '&size=' + PAGE_SIZE)
    if (resp.status === 403) {
      setMessage('운영자만 볼 수 있어요')
      return
    }
    if (!resp.ok) {
      setMessage('불러오지 못했어요 (' + resp.status + ')')
      return
    }
    const data = await resp.json()
    setMessage('')
    setCounts(data.counts)
    setItems((before) => (page === 0 ? data.items : [...before, ...data.items]))
    setNextPage(page + 1)
    setHasNext(data.hasNext)
  }

  useEffect(() => {
    if (section === 'feedback') load(0)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [section, status])

  return (
    <main className="page page-left page-tab">
      <div className="topbar">
        <h1 className="page-title">운영</h1>
      </div>

      {/* 위: 밑줄 탭 (페이지가 바뀜) — 피드백 옆 숫자 = 접수(아직 안 본 것) 개수 */}
      <div className="admin-tabs">
        {SECTIONS.map((s) => (
          <button type="button" key={s.value} className={section === s.value ? 'admin-tab admin-tab-on' : 'admin-tab'} onClick={() => setSection(s.value)}>
            {s.label}
            {s.value === 'feedback' && counts && counts.RECEIVED > 0 ? ' ' + counts.RECEIVED : ''}
          </button>
        ))}
      </div>

      {message && <p className="error">{message}</p>}

      {section === 'feedback' && counts && (
        <>
          {/* 아래: 작은 칩 (목록만 걸러짐) */}
          <div className="admin-filters">
            {FEEDBACK_STATUSES.map((s) => (
              <button type="button" key={s} className={status === s ? 'admin-filter admin-filter-on' : 'admin-filter'} onClick={() => setSearchParams({ status: s })}>
                {FEEDBACK_STATUS_LABEL[s]} {counts[s]}
              </button>
            ))}
          </div>

          {items.length === 0 && <p className="empty-text">{FEEDBACK_STATUS_LABEL[status]} 상태의 의견이 없어요</p>}
          {/* [추가]2026.12.29권성애 20-② 공통 카드 — 누르면 자세히 */}
          {items.map((f) => (
            <FeedbackCard key={f.feedbackId} feedback={f} admin onOpen={(fb) => navigate('/admin/feedback/' + fb.feedbackId)} />
          ))}
          {hasNext && (
            <button type="button" className="button feedback-more" onClick={() => load(nextPage)}>더 보기</button>
          )}
          {!hasNext && items.length > PAGE_SIZE && <p className="feedback-end">모두 봤어요</p>}
        </>
      )}

      {section === 'incident' && <p className="empty-text">장애 기록은 21번에서 만들어요</p>}
      {section === 'stat' && <p className="empty-text">숫자는 22번에서 만들어요</p>}

      <TabBar />
    </main>
  )
}
