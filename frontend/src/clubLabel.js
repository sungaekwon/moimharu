// =====================================================================
// clubLabel.js : 모임 화면에서 같이 쓰는 한글 이름표
// [추가]2026.12.25권성애
//   서버(DB)는 영어 글자(WORKOUT, MONDAY)로 주고받고, 화면에만 한글로 보여 줌
// =====================================================================

// 모임 종류 6가지 — 순서 = 04 칩 · 05 선택 버튼 순서
export const CLUB_TYPES = [
  { value: 'WORKOUT', label: '운동' },
  { value: 'STUDY', label: '스터디' },
  { value: 'HOBBY', label: '취미' },
  { value: 'MEAL', label: '식사' },
  { value: 'VOLUNTEER', label: '봉사' },
  { value: 'ETC', label: '기타' },
]

// 요일 — java.time.DayOfWeek 이름 그대로, 월요일부터
export const DAYS = [
  { value: 'MONDAY', label: '월' },
  { value: 'TUESDAY', label: '화' },
  { value: 'WEDNESDAY', label: '수' },
  { value: 'THURSDAY', label: '목' },
  { value: 'FRIDAY', label: '금' },
  { value: 'SATURDAY', label: '토' },
  { value: 'SUNDAY', label: '일' },
]

// WORKOUT → 운동
export function typeLabel(value) {
  const found = CLUB_TYPES.find((t) => t.value === value)
  return found ? found.label : value
}

// ['MONDAY','WEDNESDAY'] → '월 · 수' (없으면 '정기 요일 없음')
export function daysLabel(values) {
  if (!values || values.length === 0) {
    return '정기 요일 없음'
  }
  return DAYS.filter((d) => values.includes(d.value)).map((d) => d.label).join(' · ')
}
