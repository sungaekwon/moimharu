// [추가]2026.12.16권성애 — 리액트 시작 파일
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
// [추가]2026.12.25권성애 주소(/club, /club/new …)로 화면을 나누는 라우터
import { BrowserRouter } from 'react-router-dom'
import App from './App.jsx'
// [추가]2026.12.29권성애 화면 코드 오류 → 흰 화면 대신 오류 화면
import ErrorBoundary from './ErrorBoundary.jsx'
import './App.css'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    {/* [추가]2026.12.25권성애 App 전체를 BrowserRouter 로 감싸야 Link · Routes 를 쓸 수 있음 */}
    <BrowserRouter>
      {/* [추가]2026.12.29권성애 App 전체를 ErrorBoundary 로 감쌈 */}
      <ErrorBoundary>
        <App />
      </ErrorBoundary>
    </BrowserRouter>
  </StrictMode>
)
