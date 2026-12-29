# =====================================================================
# Dockerfile : moim-haru 앱 이미지 만들기 (리액트 + 스프링부트를 jar 하나로)
# [추가]2026.12.16권성애
#
# ★ bustour Dockerfile 과 같은 구조 + 맨 앞에 리액트 빌드 단계를 추가 = 3단 빌드
#   1단(front) : Node 로 frontend 를 빌드 → dist 폴더 (html · js · css · sw.js · 아이콘)
#   2단(build) : dist 를 스프링부트 static 폴더에 복사한 뒤 Gradle 로 jar 만들기
#   3단(실행)   : JRE 에 jar 하나만 복사
#
# ★ 서버는 빌드하지 않고 pull 만 한다 (GitHub Actions 가 빌드 → ghcr.io 에 push 예정)
#
# 내 PC 에서 시험: docker build -t moimharu:local .
# =====================================================================


# ---------------------------------------------------------------------
# 1단: 리액트 빌드 (Node 22)
# ---------------------------------------------------------------------
FROM node:22-alpine AS front
WORKDIR /front

# package.json 만 먼저 복사 → 라이브러리가 안 바뀌면 npm ci 층을 재사용(캐시)
COPY frontend/package.json frontend/package-lock.json* ./
RUN npm ci || npm install

COPY frontend/ ./
RUN npm run build


# ---------------------------------------------------------------------
# 2단: 스프링부트 jar 만들기 (JDK 21)
# ---------------------------------------------------------------------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew
# [추가]2026.12.26권성애 dependencies(목록만) → downloadDependencies(jar 까지) — build.gradle 이 안 바뀌면 이 층은 캐시
RUN ./gradlew downloadDependencies --no-daemon -q

COPY src src
# 리액트 빌드 결과를 static 에 넣음 → 스프링부트가 index.html · sw.js 를 그대로 제공
COPY --from=front /front/dist src/main/resources/static
RUN ./gradlew bootJar -x test --no-daemon


# ---------------------------------------------------------------------
# 3단: 실행용 (JRE 21 만)
# ---------------------------------------------------------------------
FROM eclipse-temurin:21-jre
WORKDIR /app
ENV TZ=Asia/Seoul

# root 가 아닌 사용자로 실행
RUN useradd -r -s /usr/sbin/nologin spring
# [추가]2026.12.28권성애 17번 로그 폴더 — spring 사용자가 쓸 수 있게 미리 만들고 주인을 바꿈
#   (도커 이름 붙은 볼륨은 처음 만들 때 이 폴더의 주인 · 내용을 그대로 복사)
RUN mkdir -p /app/logs && chown spring:spring /app/logs
# [추가]2026.12.29권성애 20번 의견 사진 폴더 (로그 폴더와 같은 방식)
RUN mkdir -p /app/uploads && chown spring:spring /app/uploads
COPY --from=build /workspace/build/libs/*.jar app.jar
USER spring

# application-prod.yml 의 server.port 와 같음
EXPOSE 8283

# 2GB 서버를 bustour 와 같이 쓰므로 bustour(512m)보다 작게
ENV JAVA_OPTS="-Xms128m -Xmx320m -Duser.timezone=Asia/Seoul"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
