// =====================================================================
// push.js : 웹 푸시 — 서비스 워커 등록 · 구독 · 테스트 발송 요청
// [추가]2026.12.16권성애
//
//   ① registerServiceWorker : /sw.js 등록
//   ② subscribePush         : 알림 권한 → 서버 공개키 받기 → 구독 → 서버에 저장
//   ③ requestTestPush       : 서버에 "테스트 알림 보내 줘" 요청
//   [추가]2026.12.26권성애 ④ getPushStatus : 이 기기 알림 상태 (홈 화면에 표시)
// =====================================================================

// ① 서비스 워커 등록 (이미 등록돼 있으면 그대로 돌려줌)
export async function registerServiceWorker() {
  if (!('serviceWorker' in navigator)) {
    throw new Error('이 브라우저는 서비스 워커를 지원하지 않아요')
  }
  if (!('PushManager' in window)) {
    // 아이폰은 "홈 화면에 추가"한 앱으로 열어야 PushManager 가 생김
    throw new Error('푸시를 쓸 수 없어요. 아이폰이라면 홈 화면에 추가한 뒤 그 아이콘으로 열어 주세요')
  }
  return navigator.serviceWorker.register('/sw.js')
}

// ② 알림 권한 요청 → 구독 → 서버 저장
export async function subscribePush() {
  const registration = await registerServiceWorker()

  // "허용" 팝업 (한 번 거절하면 브라우저 사이트 설정에서 직접 바꿔야 함)
  const permission = await Notification.requestPermission()
  if (permission !== 'granted') {
    // [추가]2026.12.26권성애 무엇을 하면 되는지까지 안내 (허용한 뒤 버튼을 다시 눌러야 구독이 저장됨)
    throw new Error('알림이 꺼져 있어요. 주소창 왼쪽 자물쇠(ⓘ) → 사이트 권한 → 알림 "허용"으로 바꾼 뒤, 이 버튼을 다시 눌러 주세요')
  }

  // 서버에서 VAPID 공개키 받기
  const keyResponse = await fetch('/api/push/public-key')
  if (!keyResponse.ok) {
    throw new Error('공개키를 받지 못했어요 (스프링부트가 켜져 있는지 확인)')
  }
  const { publicKey } = await keyResponse.json()

  // 이미 구독돼 있으면 그대로 쓰고, 없으면 새로 구독
  let subscription = await registration.pushManager.getSubscription()
  if (!subscription) {
    subscription = await registration.pushManager.subscribe({
      userVisibleOnly: true,                               // 알림 없이 몰래 푸시 금지 (필수)
      applicationServerKey: urlBase64ToUint8Array(publicKey),
    })
  }

  // 서버에는 endpoint 와 키 2개만 보냄
  const json = subscription.toJSON()
  const saveResponse = await fetch('/api/push/subscription', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ endpoint: json.endpoint, keys: json.keys }),
  })
  if (!saveResponse.ok) {
    throw new Error('구독 저장에 실패했어요')
  }
  return json.endpoint
}

// ③ 테스트 발송 요청 → 접수 성공 건수
export async function requestTestPush() {
  const response = await fetch('/api/push/test', { method: 'POST' })
  if (!response.ok) {
    throw new Error('테스트 발송 요청에 실패했어요')
  }
  const { successCount } = await response.json()
  return successCount
}

// [추가]2026.12.26권성애 ④ 이 기기 알림 상태
//   'unsupported'  : 푸시를 못 쓰는 브라우저 (아이폰은 홈 화면에 추가한 앱으로 열어야 함)
//   'default'      : 아직 물어보지 않음 (팝업이 뜰 수 있음)
//   'denied'       : 거절함 → 팝업이 다시 안 뜸, 사이트 설정에서 직접 허용해야 함
//   'notConnected' : 허용은 했는데 이 기기 구독이 없음 (사이트 설정에서 허용만 하고 버튼을 안 누른 경우)
//   'on'           : 허용 + 구독 있음
export async function getPushStatus() {
  if (!('serviceWorker' in navigator) || !('PushManager' in window) || !('Notification' in window)) {
    return 'unsupported'
  }
  if (Notification.permission === 'denied') {
    return 'denied'
  }
  if (Notification.permission === 'default') {
    return 'default'
  }
  // 권한은 허용 → 이 기기(브라우저)에 구독이 있는지
  const registration = await navigator.serviceWorker.getRegistration()
  const subscription = registration ? await registration.pushManager.getSubscription() : null
  return subscription ? 'on' : 'notConnected'
}

// VAPID 공개키(base64url 글자)를 브라우저가 원하는 바이트 배열로 바꿈
function urlBase64ToUint8Array(base64String) {
  const padding = '='.repeat((4 - (base64String.length % 4)) % 4)
  const base64 = (base64String + padding).replace(/-/g, '+').replace(/_/g, '/')
  const raw = atob(base64)
  const output = new Uint8Array(raw.length)
  for (let i = 0; i < raw.length; i++) {
    output[i] = raw.charCodeAt(i)
  }
  return output
}
