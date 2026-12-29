// =====================================================================
// feedbackLabel.js : 의견 종류 · 화면 · 상태 글자와 날짜 모양 (여러 화면이 같이 씀)
// [추가]2026.12.29권성애 20-② FeedbackPage.jsx 안에 있던 것을 옮김
//   (FeedbackCard 와 FeedbackPage 가 서로 불러오는 고리를 끊으려고 — clubLabel.js 와 같은 방식)
// =====================================================================

export const FEEDBACK_CATEGORIES = [
  { value: 'ERROR', label: '오류' },
  { value: 'INCONVENIENCE', label: '불편' },
  { value: 'SUGGESTION', label: '제안' },
]

export const FEEDBACK_SCREENS = [
  { value: 'HOME', label: '홈' },
  { value: 'CLUB', label: '모임' },
  { value: 'RECORD', label: '기록' },
  { value: 'ME', label: '내 정보' },
  { value: 'LOGIN', label: '로그인' },
  { value: 'ALARM', label: '알림' },
  { value: 'ETC', label: '기타' },
]

export const FEEDBACK_STATUSES = ['RECEIVED', 'CHECKED', 'DONE', 'REJECTED']
export const FEEDBACK_STATUS_LABEL = { RECEIVED: '접수', CHECKED: '확인', DONE: '반영', REJECTED: '안 함' }
export const FEEDBACK_CATEGORY_LABEL = Object.fromEntries(FEEDBACK_CATEGORIES.map((c) => [c.value, c.label]))
export const FEEDBACK_SCREEN_LABEL = Object.fromEntries(FEEDBACK_SCREENS.map((s) => [s.value, s.label]))

// "2026-01-02T10:20:00" → "1.02 토"
export function shortDate(text) {
  const d = new Date(text)
  return d.getMonth() + 1 + '.' + String(d.getDate()).padStart(2, '0') + ' ' + '일월화수목금토'[d.getDay()]
}

// "2026-01-02T10:20:00" → "1.02 토 10:20" (자세히 화면)
export function shortDateTime(text) {
  const d = new Date(text)
  return shortDate(text) + ' ' + String(d.getHours()).padStart(2, '0') + ':' + String(d.getMinutes()).padStart(2, '0')
}
