// =====================================================================
// ErrorBoundary.jsx : 화면 코드 오류(리액트가 그리다 멈춤)를 잡아 흰 화면 대신 오류 화면
// [추가]2026.12.29권성애 오류 화면
//   리액트가 화면 오류를 잡는 방법은 "클래스 컴포넌트의 getDerivedStateFromError" 하나뿐이라 클래스로 씀
//   main.jsx 에서 <App /> 를 감쌈 → App 아래 어디서 오류가 나도 여기서 멈춤
//   (fetch 응답 오류는 여기서 안 잡힘 — 그건 화면마다 errorFromResponse 로)
// =====================================================================
import { Component } from 'react'
import ErrorPage from './pages/ErrorPage.jsx'

export default class ErrorBoundary extends Component {
  constructor(props) {
    super(props)
    this.state = { hasError: false }
  }

  // 아래 화면에서 오류가 나면 리액트가 부름 → 다음 그리기에서 오류 화면
  static getDerivedStateFromError() {
    return { hasError: true }
  }

  // 개발자 도구 콘솔에 원인 남기기 (F12)
  componentDidCatch(error, info) {
    console.error('화면 오류', error, info.componentStack)
  }

  render() {
    if (this.state.hasError) {
      return <ErrorPage kind="server" sub="화면을 그리다 문제가 생겼어요. 새로 고침하거나 홈으로 가 주세요" />
    }
    return this.props.children
  }
}
