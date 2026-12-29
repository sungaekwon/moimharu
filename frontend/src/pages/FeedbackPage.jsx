// =====================================================================
// FeedbackPage.jsx : 의견 보내기 (주소 /feedback, 내 정보에서 들어옴)
// [추가]2026.12.29권성애 20번
//   POST /api/feedback                    — FormData (category · screen · content · image 선택) → 201
//   GET  /api/feedback/me?page=&size=10   — 내가 보낸 의견 한 쪽 {"items","hasNext","total"} (20-②)
//   GET  /api/feedback/{id}/image         — 내 사진 (<img src> 로 바로, 세션 쿠키가 같이 감)
//   사진 1장 · 5MB · jpg · png · webp (서버도 한 번 더 확인)
// [추가]2026.12.29권성애 20-② 목록 = 10개씩 [더 보기] · 카드는 FeedbackCard (상태 오른쪽 위 고정 · 썸네일 · 2줄)
//   종류 · 화면 · 상태 글자는 feedbackLabel.js 로 옮김 · 아래 탭(TabBar) 추가
// =====================================================================
import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
// [추가]2026.12.29권성애 아래 탭
import TabBar from '../TabBar.jsx'
import FeedbackCard from '../FeedbackCard.jsx'
import { FEEDBACK_CATEGORIES, FEEDBACK_SCREENS } from '../feedbackLabel.js'

const MAX_BYTES = 5 * 1024 * 1024
const IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp']
// [추가]2026.12.29권성애 20-② 한 번에 불러오는 개수
const PAGE_SIZE = 10

export default function FeedbackPage() {
  const [category, setCategory] = useState('ERROR')
  const [screen, setScreen] = useState('HOME')
  const [content, setContent] = useState('')
  // 고른 사진 (File) 과 미리 보기 주소
  const [image, setImage] = useState(null)
  const [preview, setPreview] = useState('')
  // [추가]2026.12.29권성애 고른 사진이 안 맞을 때(5MB 넘음 · 종류) 글 — 이 글이 있으면 보내기를 막음
  const [imageError, setImageError] = useState('')
  // [추가]2026.12.29권성애 20-② 내가 보낸 의견: 지금까지 불러온 것 · 다음 쪽 번호 · 더 있나 · 전체 개수
  const [mine, setMine] = useState([])
  const [nextPage, setNextPage] = useState(0)
  const [hasNext, setHasNext] = useState(false)
  const [total, setTotal] = useState(0)
  const [message, setMessage] = useState('')
  const [done, setDone] = useState('')
  const [busy, setBusy] = useState(false)

  // [추가]2026.12.29권성애 20-② page 쪽을 불러옴 — 0 이면 처음부터 새로, 아니면 뒤에 이어 붙임
  async function loadMine(page) {
    const resp = await fetch('/api/feedback/me?page=' + page + '&size=' + PAGE_SIZE)
    if (!resp.ok) return
    const data = await resp.json()
    setMine((before) => (page === 0 ? data.items : [...before, ...data.items]))
    setNextPage(page + 1)
    setHasNext(data.hasNext)
    setTotal(data.total)
  }

  useEffect(() => {
    loadMine(0)
  }, [])

  // 미리 보기 주소는 다 쓰면 풀어 줌 (메모리)
  useEffect(() => {
    return () => {
      if (preview) URL.revokeObjectURL(preview)
    }
  }, [preview])

  // 사진 고르기 — 종류 · 크기를 먼저 확인 (보내기 전에 바로 알려 줌)
  function handleImage(e) {
    const file = e.target.files[0]
    e.target.value = ''
    if (!file) return
    // [추가]2026.12.29권성애 안 맞는 사진 → 앞에 고른 사진도 비우고 imageError 에 글 (보내기 막음)
    if (!IMAGE_TYPES.includes(file.type)) {
      removeImage()
      setImageError('사진(jpg · png · webp)만 올릴 수 있어요')
      return
    }
    if (file.size > MAX_BYTES) {
      removeImage()
      setImageError('사진이 5MB 를 넘어요 (' + (file.size / 1024 / 1024).toFixed(1) + 'MB) — 다른 사진을 골라 주세요')
      return
    }
    setImageError('')
    setImage(file)
    setPreview(URL.createObjectURL(file))
  }

  function removeImage() {
    setImage(null)
    setPreview('')
  }

  async function handleSubmit(e) {
    e.preventDefault()
    if (!content.trim()) {
      setMessage('내용을 써 주세요')
      return
    }
    // [추가]2026.12.29권성애 안 맞는 사진을 골랐던 상태면 보내지 않음 (사진 없이 몰래 글만 가지 않게)
    if (imageError) {
      setMessage('사진을 다시 고르거나, 사진 없이 보내려면 [사진 없이 보내기]를 눌러 주세요')
      return
    }
    setBusy(true)
    setMessage('')
    // FormData = 글 칸 + 파일을 한 번에 보내는 모양 (Content-Type 은 브라우저가 알아서 붙임 — 직접 적으면 안 됨)
    const form = new FormData()
    form.append('category', category)
    form.append('screen', screen)
    form.append('content', content.trim())
    if (image) form.append('image', image)
    try {
      const resp = await fetch('/api/feedback', { method: 'POST', body: form })
      if (resp.status === 413) {
        setMessage('사진이 너무 커요 (5MB 까지)')
        return
      }
      if (!resp.ok) {
        setMessage('보내지 못했어요 (' + resp.status + ')')
        return
      }
      setContent('')
      removeImage()
      setDone('보냈습니다! 아래 "내가 보낸 의견" 에서 내용을 확인할 수 있습니다')
      // [추가]2026.12.29권성애 20-② 방금 보낸 것이 맨 위에 오게 처음부터 다시
      loadMine(0)
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="page page-left page-tab">
      <div className="topbar">
        <Link to="/me" className="back-link">‹ 내 정보</Link>
        <h1 className="page-title">의견 보내기</h1>
      </div>

      <form onSubmit={handleSubmit}>
        <div className="field">
          <span className="field-label">종류</span>
          <div className="chips">
            {FEEDBACK_CATEGORIES.map((c) => (
              <button type="button" key={c.value} className={category === c.value ? 'chip chip-selected' : 'chip'} onClick={() => setCategory(c.value)}>
                {c.label}
              </button>
            ))}
          </div>
        </div>

        <label className="field">
          <span className="field-label">어느 화면</span>
          <select className="input" value={screen} onChange={(e) => setScreen(e.target.value)}>
            {FEEDBACK_SCREENS.map((s) => (
              <option key={s.value} value={s.value}>{s.label}</option>
            ))}
          </select>
        </label>

        <label className="field">
          <span className="field-label">내용 <span className="feedback-count">{content.length} / 500</span></span>
          <textarea className="input textarea" value={content} maxLength={500}
            placeholder="예) 네이버로 로그인하면 흰 화면만 나와요" onChange={(e) => setContent(e.target.value)} />
        </label>

        <div className="field">
          <span className="field-label">사진 (선택 · 1장 · 5MB 까지)</span>
          {preview ? (
            <div className="feedback-preview">
              <img src={preview} alt="고른 사진" />
              <button type="button" className="button-text feedback-remove" onClick={removeImage}>✕ 빼기</button>
            </div>
          ) : (
            <label className="feedback-pick">
              사진 고르기
              <input type="file" accept="image/jpeg,image/png,image/webp" onChange={handleImage} hidden />
            </label>
          )}
          {/* [추가]2026.12.29권성애 안 맞는 사진 안내 + 사진 없이 보내기 (이 글을 지워야 보내기가 됨) */}
          {imageError && (
            <div className="feedback-image-error">
              <p className="error">{imageError}</p>
              <button type="button" className="button-text feedback-remove" onClick={() => { setImageError(''); setMessage('') }}>
                사진 없이 보내기
              </button>
            </div>
          )}
        </div>

        {message && <p className="error">{message}</p>}
        {done && <p className="feedback-done">{done}</p>}

        <button type="submit" className="button button-primary" disabled={busy}>
          {busy ? '보내는 중…' : '보내기'}
        </button>
      </form>

      <h2 className="section-title">내가 보낸 의견 {total > 0 && <span className="feedback-total">{total}건</span>}</h2>
      {mine.length === 0 && <p className="empty-text">아직 보낸 의견이 없어요</p>}
      {/* [추가]2026.12.29권성애 20-② 공통 카드 — 누르면 글 전체 · 운영자 답 */}
      {mine.map((f) => (
        <FeedbackCard key={f.feedbackId} feedback={f} />
      ))}
      {hasNext && (
        <button type="button" className="button feedback-more" onClick={() => loadMine(nextPage)}>
          더 보기 ({total - mine.length}건 더)
        </button>
      )}

      {/* [추가]2026.12.29권성애 아래 탭 (이 화면은 "내 정보" 탭으로 켜짐) */}
      <TabBar />
    </main>
  )
}
