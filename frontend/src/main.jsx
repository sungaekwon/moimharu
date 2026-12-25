// [추가]2026.12.16권성애 — 리액트 시작 파일
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
// [추가]2026.12.25권성애 주소(/club, /club/new …)로 화면을 나누는 라우터
import { BrowserRouter } from 'react-router-dom'
import App from './App.jsx'
import './App.css'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    {/* [추가]2026.12.25권성애 App 전체를 BrowserRouter 로 감싸야 Link · Routes 를 쓸 수 있음 */}
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </StrictMode>
)
