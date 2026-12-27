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

// [추가]2026.12.25권성애 10번 일정 — 날짜 · 시간 한글 표시

// 요일 한 글자 — JS getDay() 순서 (0 = 일요일)
const WEEK_LABELS = ['일', '월', '화', '수', '목', '금', '토']

// '07:00:00' 또는 '07:00' → '오전 7:00' / '19:30' → '오후 7:30' / '12:00' → '오후 12:00'
export function timeLabel(value) {
  if (!value) {
    return ''
  }
  const [h, m] = value.split(':').map(Number)
  const ampm = h < 12 ? '오전' : '오후'
  // 0시 → 12, 13시 → 1
  const hour12 = h % 12 === 0 ? 12 : h % 12
  return ampm + ' ' + hour12 + ':' + String(m).padStart(2, '0')
}

// Date → '2026-12-28' (서버에 보내는 모양). toISOString 은 UTC 라 한국 새벽에 하루 밀려서 직접 만듦
export function toDateValue(date) {
  const y = date.getFullYear()
  const mo = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return y + '-' + mo + '-' + d
}

// '2026-12-28' → Date (그 날 0시, 내 기기 시간대)
export function fromDateValue(value) {
  const [y, mo, d] = value.split('-').map(Number)
  return new Date(y, mo - 1, d)
}

// '2026-12-28' → '12/28(월)' / 오늘이면 '오늘 12/25(금)', 내일이면 '내일 12/26(토)'
export function dateLabel(value) {
  const date = fromDateValue(value)
  const text = (date.getMonth() + 1) + '/' + date.getDate() + '(' + WEEK_LABELS[date.getDay()] + ')'
  const today = toDateValue(new Date())
  const tomorrowDate = new Date()
  tomorrowDate.setDate(tomorrowDate.getDate() + 1)
  if (value === today) {
    return '오늘 ' + text
  }
  if (value === toDateValue(tomorrowDate)) {
    return '내일 ' + text
  }
  return text
}

// Date → 'MONDAY' 같은 DAYS 값 (정기 요일 점 표시에 사용). getDay() 0 = 일요일 → DAYS 의 6번째
export function dayValueOf(date) {
  return DAYS[(date.getDay() + 6) % 7].value
}

// Date → '일' ~ '토' 한 글자
export function weekLabelOf(date) {
  return WEEK_LABELS[date.getDay()]
}

// [추가]2026.12.26권성애 12번 하루 할 일 — 시간대 (서버 TimeSlot enum 순서 그대로 = 홈 정렬 순서)
export const TIME_SLOTS = [
  { value: 'MORNING', label: '아침' },
  { value: 'LUNCH', label: '점심' },
  { value: 'EVENING', label: '저녁' },
  { value: 'ALLDAY', label: '하루 종일' },
]

// 'MORNING' → '아침'
export function slotLabel(value) {
  const found = TIME_SLOTS.find((s) => s.value === value)
  return found ? found.label : value
}

// [추가]2026.12.26권성애 ScheduleCreatePage 에 있던 함수를 옮겨 홈 · 할 일 추가와 같이 씀
//   date 가 들어 있는 주의 월요일 0시 (date 를 안 주면 이번 주)
export function getThisMonday(date = new Date()) {
  const monday = new Date(date)
  monday.setHours(0, 0, 0, 0)
  // getDay(): 일 0 ~ 토 6 → 월요일까지 며칠 전인지 (일요일은 6일 전)
  const diff = (monday.getDay() + 6) % 7
  monday.setDate(monday.getDate() - diff)
  return monday
}

// [추가]2026.12.27권성애 13번 하루 돌아보기 — 기분 5단계 (서버 Mood enum 이름 그대로)
export const MOODS = [
  { value: 'GREAT', label: '최고' },
  { value: 'GOOD', label: '좋음' },
  { value: 'SOSO', label: '보통' },
  { value: 'BAD', label: '별로' },
  { value: 'TIRED', label: '지침' },
]

// 'GOOD' → '좋음' (모르는 값은 그대로)
export function moodLabel(value) {
  const found = MOODS.find((m) => m.value === value)
  return found ? found.label : value
}
