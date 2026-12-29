// =====================================================================
// MemberContext.js : 로그인한 회원 정보를 아래 화면 어디서나 꺼내 쓰게 하는 통로
// [추가]2026.12.29권성애 20번
//   App.jsx 가 /api/member/me 로 받은 member 를 <MemberContext.Provider value={member}> 로 감쌈
//   → TabBar 가 useContext(MemberContext) 로 role 을 보고 운영 탭을 보여 줌
//   (화면마다 props 로 member 를 내려 주지 않아도 됨)
// =====================================================================
import { createContext } from 'react'

export const MemberContext = createContext(null)
