// =====================================================================
// TabBar.jsx : 화면 아래 탭 바 (홈 · 모임 · 기록)
// [추가]2026.12.27권성애 13번
//   홈(/) · 내 모임(/club) · 내 기록(/record) 세 화면에만 붙임 (상세 · 추가 화면은 제목 줄 ‹ / 홈)
//   [추가]2026.12.27권성애 14번 "내 정보"(화면 12) 추가 → 4개
// =====================================================================
import { Link, useLocation } from 'react-router-dom'

const TABS = [
  { to: '/', label: '홈' },
  { to: '/club', label: '모임' },
  { to: '/record', label: '기록' },
  // [추가]2026.12.27권성애 14번 화면 12 내 정보
  { to: '/me', label: '내 정보' },
]

export default function TabBar() {
  const location = useLocation()

  // [추가]2026.12.27권성애 지금 탭인지: 홈은 / 만, 나머지는 그 주소로 시작하면 (/club/2 상세도 "모임")
  function isOn(to) {
    return to === '/' ? location.pathname === '/' : location.pathname.startsWith(to)
  }

  return (
    <nav className="tab-bar">
      {TABS.map((tab) => (
        <Link
          key={tab.to}
          to={tab.to}
          className={isOn(tab.to) ? 'tab-item tab-item-on' : 'tab-item'}
        >
          {tab.label}
        </Link>
      ))}
    </nav>
  )
}
