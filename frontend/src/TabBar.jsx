// =====================================================================
// TabBar.jsx : 화면 아래 탭 바 (홈 · 모임 · 기록)
// [추가]2026.12.27권성애 13번
//   홈(/) · 내 모임(/club) · 내 기록(/record) 세 화면에만 붙임 (상세 · 추가 화면은 제목 줄 ‹ / 홈)
//   [추가]2026.12.27권성애 14번 "내 정보"(화면 12) 추가 → 4개
// =====================================================================
import { useContext } from 'react'
import { Link, useLocation } from 'react-router-dom'
// [추가]2026.12.29권성애 20번 로그인한 회원 (role 로 운영 탭)
import { MemberContext } from './MemberContext.js'

const TABS = [
  { to: '/', label: '홈' },
  { to: '/club', label: '모임' },
  { to: '/record', label: '기록' },
  // [추가]2026.12.27권성애 14번 화면 12 내 정보
  { to: '/me', label: '내 정보' },
]

// [추가]2026.12.29권성애 20번 운영자에게만 보이는 다섯째 탭
const ADMIN_TAB = { to: '/admin', label: '운영' }

export default function TabBar() {
  const location = useLocation()
  const member = useContext(MemberContext)
  // [추가]2026.12.29권성애 20번 운영자면 탭 5개, 아니면 4개 그대로
  const tabs = member && member.role === 'ADMIN' ? [...TABS, ADMIN_TAB] : TABS

  // [추가]2026.12.27권성애 지금 탭인지: 홈은 / 만, 나머지는 그 주소로 시작하면 (/club/2 상세도 "모임")
  // [추가]2026.12.29권성애 의견 보내기(/feedback)는 내 정보에서 들어오는 화면이라 "내 정보" 탭을 켬
  function isOn(to) {
    if (to === '/me' && location.pathname.startsWith('/feedback')) {
      return true
    }
    return to === '/' ? location.pathname === '/' : location.pathname.startsWith(to)
  }

  return (
    <nav className="tab-bar">
      {tabs.map((tab) => (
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
