// [추가]2026.12.16권성애 — Vite 설정
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // 개발할 때: 리액트(5173)에서 /api 로 보내는 요청을 스프링부트(8173)로 넘김
    //   → 브라우저 입장에서는 같은 주소라 CORS 설정이 필요 없음
    proxy: {
      '/api': 'http://localhost:8173',   // [추가]2026.12.18권성애 8080 → 8173
      // [추가]2026.12.24권성애 카카오 로그인 시작 주소도 스프링부트로
      //   changeOrigin: true → 스프링이 "localhost:8173" 으로 알아서 Redirect URI 를
      //   http://localhost:8173/login/oauth2/code/kakao 로 만듦 (카카오 콘솔에 등록한 주소)
      '/oauth2': { target: 'http://localhost:8173', changeOrigin: true },
    },
  },
  build: {
    // 빌드 결과 폴더 (Dockerfile 이 이 폴더를 스프링부트 static 에 복사)
    outDir: 'dist',
  },
})
