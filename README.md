# moim-haru

모임 참석도, 나의 하루도 한곳에서 같이 챙기는 서비스 (React PWA + Spring Boot 4 + MySQL)

[추가]2026.12.16권성애 — 지금 단계: 프로젝트 뼈대 + 웹 푸시 테스트

---

## ★ 중요: 꼭 알고 있어야 할 설정

| 구분 | 내 PC (개발) | 서버 (43.200.15.96, 2GB) |
|---|---|---|
| 주소 | localhost:5173 (리액트) · localhost:8080 (스프링) | https://moimharu.trave2026.kro.kr |
| 앱 포트 | 8080 | moimharu-app **8283** (expose만) |
| MySQL | Docker, PC **3305** → 컨테이너 3306 | **bustour-mysql 같이 사용** (호스트 `mysql`:3306) |
| DB · 계정 | moimharu / moimharu | moimharu / moimharu (moimharu.* 권한만) |
| 볼륨 | moimharu_mysql-data | 없음 (bustour_mysql-data 안에 저장) |
| compose | docker-compose.yml (MySQL만) | docker-compose.prod.yml (app만, bustour_default 네트워크) |
| 비밀 값 | src/main/resources/application-local.yml | ~/moimharu/.env |
| JVM | 제한 없음 | -Xms128m -Xmx320m |
| 커넥션 풀 | 기본 | 5 (bustour 20 + 5 < max-connections 50) |
| VAPID subject | mailto:kwonsungae88@gmail.com | 같음 |

| 같은 서버의 다른 것 | 주소 · 포트 |
|---|---|
| bustour | bustour.trave2026.kro.kr · bustour-app 8282 |
| portfolio | portfolio.trave2026.kro.kr · 정적 html |
| Nginx · certbot · MySQL | 모두 bustour 의 docker-compose.yml 안 |
| 로컬 포트 | bustour MySQL 3307 / moim-haru MySQL 3305 |

### ⚠ 같이 쓰면서 생긴 위험

- bustour 폴더에서 `docker compose down -v` → **moimharu DB 까지 삭제** (같은 볼륨)
- bustour 폴더에서 `docker compose down` → **moim-haru 도 접속 불가** (Nginx · MySQL 이 꺼짐)
- 자세한 목록은 맨 아래 "조심할 명령어"

---

## 처음 한 번 준비

1. **VAPID 키 만들기** (Node 필요, 아무 폴더에서)
   ```
   npx web-push generate-vapid-keys
   ```
   나온 Public Key · Private Key 를 `src/main/resources/application-local.yml` 에 붙여 넣기
   (서버 .env 에도 같은 한 쌍. 개인키는 깃에 올리지 않기)

2. **스프링부트 버전 맞추기**: `build.gradle` 의 스프링부트 버전 · 스타터 이름을 bustour 와 같게

## 실행 순서 (내 PC)

```
# 1) MySQL (프로젝트 폴더)
docker compose up -d

# 2) 스프링부트 (프로젝트 폴더) → localhost:8080, push_subscription 테이블 자동 생성
./gradlew bootRun          (윈도우: gradlew.bat bootRun)

# 3) 리액트 (frontend 폴더)
cd frontend
npm install
npm run dev                → localhost:5173
```

## 웹 푸시 테스트

1. PC 크롬 `localhost:5173` → **알림 허용하기** → **테스트 발송** → 화면 구석에 알림
2. 안드로이드 폰: USB 연결 + 개발자 옵션 USB 디버깅 켜기
   → PC 크롬 주소창 `chrome://inspect` → Port forwarding → `5173` → `localhost:5173` 추가
   → 폰 크롬에서 `localhost:5173` → 같은 순서 → **폰 진동 알림 확인**
3. USB 없이 하려면 ngrok (`ngrok http 5173`) — vite.config.js 의 server.allowedHosts 에 ngrok 주소 추가 필요

---

## ⚠ 조심할 명령어 (서버)

| 명령 | 어디서 | 결과 | 대신 쓸 것 |
|---|---|---|---|
| `docker compose down -v` | ~/bustour | **bustour · moimharu DB 전부 삭제** | `docker compose down` (볼륨 유지) |
| `docker compose down` | ~/bustour | Nginx · MySQL 꺼짐 → moim-haru 도 멈춤 | 앱만: `docker compose up -d --no-deps app` · `docker compose restart app` |
| `docker volume rm bustour_mysql-data` | 어디서든 | DB 전부 삭제 | 쓰지 않기 |
| `docker volume prune` · `docker system prune --volumes` | 어디서든 | 멈춘 컨테이너의 볼륨까지 삭제될 수 있음 | `docker image prune` (이미지만) |
| `docker rm -f bustour-mysql` · `docker compose restart mysql` | ~/bustour | 두 서비스 DB 가 동시에 끊김 | 꼭 필요할 때만, 사용자 적은 시간에 |
| `nginx -s reload` (설정 수정 후 바로) | bustour-nginx | 설정 오류면 세 서비스 모두 접속 불가 | 먼저 `docker compose exec nginx nginx -t` 로 검사 |
| `DROP DATABASE` · root 로 접속해 작업 | MySQL | 다른 서비스 DB 까지 건드릴 수 있음 | 앱별 계정(moimharu)으로 작업 |
| `docker compose -f docker-compose.prod.yml down` | ~/moimharu | moim-haru 만 꺼짐 | ✔ 안전 |
