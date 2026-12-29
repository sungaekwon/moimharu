// =====================================================================
// ErrorPage.jsx : 오류 화면 하나 (글과 버튼만 바뀜)
// [추가]2026.12.29권성애 오류 화면
//   kind  : notFound(404) · forbidden(403) · offline(인터넷 끊김) · server(그 밖의 모든 오류)
//   title · sub : 화면마다 더 알맞은 글로 바꿀 때 (예: "없는 모임이에요")
//   requestId · status : server 일 때 맨 아래 작은 회색 글자 "오류 번호 7f3c91ab · 500"
//     → 사용자가 캡처해 의견으로 보내면 운영자가 grep "req=7f3c91ab" 로 로그를 찾음
//   [홈으로] 는 <a href="/"> (화면 전체를 새로 불러서, 화면 코드 오류 뒤에도 깨끗하게)
// =====================================================================

const KINDS = {
  notFound: { big: '404', title: '찾는 화면이 없어요', sub: '주소가 바뀌었거나 지워진 화면이에요', retry: false },
  forbidden: { big: '403', title: '볼 수 없는 화면이에요', sub: '볼 수 있는 사람만 들어올 수 있어요', retry: false },
  offline: { big: '···', title: '인터넷 연결을 확인해 주세요', sub: '와이파이나 데이터가 꺼져 있는지 봐 주세요', retry: true },
  server: { big: '!', title: '잠깐 문제가 생겼어요', sub: '잠시 뒤 다시 시도해 주세요. 계속되면 이 화면을 캡처해 의견으로 보내 주세요', retry: true },
}

// 응답 → 오류 화면 정보 (404 → notFound, 403 → forbidden, 그 밖 → server + 요청 번호)
//   예) if (!resp.ok) { setError(errorFromResponse(resp)); return }
export function errorFromResponse(resp, texts = {}) {
  const kind = resp.status === 404 ? 'notFound' : resp.status === 403 ? 'forbidden' : 'server'
  return { kind, status: resp.status, requestId: resp.headers.get('X-Request-Id') || '', ...(texts[resp.status] || {}) }
}

// fetch 자체가 실패(서버에 닿지 못함) → 인터넷 끊김 화면
export const OFFLINE_ERROR = { kind: 'offline' }

export default function ErrorPage({ kind = 'server', title, sub, requestId, status }) {
  const info = KINDS[kind] || KINDS.server
  return (
    <main className="page error-page">
      <div className="error-big">{info.big}</div>
      <h1 className="error-title">{title || info.title}</h1>
      <p className="error-sub">{sub || info.sub}</p>
      {info.retry && (
        <button type="button" className="button button-primary" onClick={() => window.location.reload()}>다시 시도</button>
      )}
      <a href="/" className={info.retry ? 'button button-link' : 'button button-primary button-link'}>홈으로</a>
      {kind === 'server' && (requestId || status) && (
        <p className="error-id">오류 번호 <b>{requestId || '없음'}</b>{status ? ' · ' + status : ''}</p>
      )}
    </main>
  )
}
