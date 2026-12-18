// =====================================================================
// sw.js : 서비스 워커 — 화면이 닫혀 있어도 브라우저가 이 파일만 깨워서 실행
// [추가]2026.12.16권성애
//   push              : 푸시가 도착하면 OS 알림을 띄움 (진동 여부는 폰 알림 설정이 결정)
//   notificationclick : 알림을 누르면 해당 화면을 열거나, 이미 열린 창이 있으면 그 창으로
// ★ public 폴더라 빌드 후에도 주소가 /sw.js 그대로 (서비스 워커는 주소가 바뀌면 안 됨)
// =====================================================================

self.addEventListener("push", (event) => {
  let data = { title: "moim-haru", body: "새 알림이 있어요", url: "/" };
  if (event.data) {
    try {
      data = { ...data, ...event.data.json() };
    } catch (e) {
      data.body = event.data.text();
    }
  }

  // waitUntil: 알림을 다 띄울 때까지 서비스 워커를 살려 둠
  event.waitUntil(
    self.registration.showNotification(data.title, {
      body: data.body,
      icon: "/icon-192.png",
      badge: "/icon-192.png",
      vibrate: [200, 100, 200], // 원하는 진동 패턴 (안드로이드 일부만 반영, 아이폰은 기본 진동)
      data: { url: data.url },
    }),
  );
});

// [추가]2026.12.16권성애 새 sw.js 를 바로 쓰고(skipWaiting), 이미 열린 창도 바로 관리(clients.claim)
//   → 관리 안 되는 창이면 navigate()가 실패해서 알림 클릭이 안 되던 문제 해결
self.addEventListener("install", () => {
  self.skipWaiting();
});

self.addEventListener("activate", (event) => {
  event.waitUntil(self.clients.claim());
});

// [추가]2026.12.16권성애 알림 클릭: 열린 창이 있으면 그 창을 앞으로(필요할 때만 주소 이동), 없으면 새 창
self.addEventListener("notificationclick", (event) => {
  event.notification.close();
  const url = new URL(
    (event.notification.data && event.notification.data.url) || "/",
    self.location.origin,
  ).href;

  event.waitUntil(
    self.clients
      .matchAll({ type: "window", includeUncontrolled: true })
      .then(async (windowList) => {
        for (const client of windowList) {
          if (client.url.startsWith(self.location.origin)) {
            await client.focus();
            if (client.url !== url && "navigate" in client) {
              try {
                await client.navigate(url);
              } catch (e) {
                // 관리 안 되는 창이면 이동 실패 → 앞으로 가져오기만 함
              }
            }
            return;
          }
        }
        await self.clients.openWindow(url);
      }),
  );
});
