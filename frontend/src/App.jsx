// =====================================================================
// App.jsx : ★ 웹 푸시 테스트 화면 (임시) — 기능 개발 때 01 로그인 · 03 홈 화면으로 바뀜
// [추가]2026.12.16권성애
// =====================================================================
import { useState } from 'react'
import { subscribePush, requestTestPush } from './push.js'

export default function App() {
  const [message, setMessage] = useState('알림 허용 → 테스트 발송 순서로 눌러 보세요')
  const [busy, setBusy] = useState(false)

  // 버튼 공통: 누르는 동안 버튼을 잠가서 두 번 눌리지 않게
  async function run(action) {
    setBusy(true)
    try {
      await action()
    } catch (e) {
      setMessage(e.message)
    } finally {
      setBusy(false)
    }
  }

  function handleSubscribe() {
    run(async () => {
      await subscribePush()
      setMessage('구독 완료! 이제 테스트 발송을 눌러 보세요')
    })
  }

  function handleTestPush() {
    run(async () => {
      const count = await requestTestPush()
      setMessage(count > 0 ? `${count}개 기기로 보냈어요. 알림과 진동을 확인해 보세요` : '보낼 구독이 없어요. 먼저 알림을 허용해 주세요')
    })
  }

  return (
    <main className="page">
      <img className="logo" src="/icon-192.png" alt="" />
      <h1 className="title">moim-haru</h1>
      <p className="subtitle">웹 푸시 테스트</p>

      <div className="card">
        <p className="message">{message}</p>
        <button className="button button-primary" onClick={handleSubscribe} disabled={busy}>
          알림 허용하기
        </button>
        <button className="button" onClick={handleTestPush} disabled={busy}>
          테스트 발송
        </button>
      </div>

      <p className="hint">아이폰은 사파리 공유 버튼 → "홈 화면에 추가" 후 그 아이콘으로 열어야 알림이 와요</p>
    </main>
  )
}
