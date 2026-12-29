package com.moimharu.global.file;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

// [추가]2026.12.29권성애 20번 — 사진 저장 · 읽기 (의견 보내기 첨부 1장)
//   저장 폴더: moimharu.upload-dir (내 PC = 프로젝트의 uploads / 서버 = /app/uploads, 도커 볼륨)
//   ★ 올린 사람이 붙인 파일 이름 · 브라우저가 말한 종류(Content-Type)는 믿지 않음
//     → 파일 맨 앞 몇 바이트(매직 넘버)로 진짜 jpg · png · webp 인지 확인하고, 이름은 무작위로 새로 만듦
//   ★ 누구나 여는 주소(정적 파일)로 두지 않음 → 컨트롤러가 본인 · 운영자인지 확인한 뒤 load 로 읽어서 보냄
@Component
public class ImageStorage {

    // 5MB (application.yml 의 업로드 한도와 같음 — 여기서 한 번 더 확인)
    private static final long MAX_BYTES = 5L * 1024 * 1024;

    private final Path uploadDir;

    public ImageStorage(@Value("${moimharu.upload-dir:uploads}") String uploadDir) throws IOException {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadDir);
    }

    // 사진 저장 → 새 파일 이름 (예: 3f2a9c….png) / 사진이 없으면 null
    //   400 = 5MB 넘음 · jpg · png · webp 가 아님
    public String save(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사진은 5MB 까지예요");
        }
        try {
            String ext = detectExt(file);
            if (ext == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "사진(jpg · png · webp)만 올릴 수 있어요");
            }
            String name = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, uploadDir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            }
            return name;
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "사진을 저장하지 못했어요", e);
        }
    }

    // 저장된 사진 읽기 (파일 이름은 DB 에서 꺼낸 것만 받음)
    //   이름에 / 나 .. 가 섞여 폴더 밖을 가리키면 거절 (혹시 모를 경로 조작 막기)
    public byte[] load(String name) {
        Path path = uploadDir.resolve(name).normalize();
        if (!path.startsWith(uploadDir) || !Files.exists(path)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "사진이 없어요");
        }
        try {
            return Files.readAllBytes(path);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "사진을 읽지 못했어요", e);
        }
    }

    // 확장자로 응답 종류 정하기 (저장할 때 우리가 붙인 확장자라 믿을 수 있음)
    public MediaType mediaTypeOf(String name) {
        if (name.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        if (name.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }
        return MediaType.IMAGE_JPEG;
    }

    // 파일 맨 앞 12바이트로 진짜 종류 알아내기
    //   jpg : FF D8 FF / png : 89 50 4E 47 / webp : "RIFF" ···· "WEBP"
    private String detectExt(MultipartFile file) throws IOException {
        byte[] head = new byte[12];
        int read;
        try (InputStream in = file.getInputStream()) {
            read = in.readNBytes(head, 0, 12);
        }
        if (read >= 3 && (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8 && (head[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (read >= 4 && (head[0] & 0xFF) == 0x89 && head[1] == 'P' && head[2] == 'N' && head[3] == 'G') {
            return "png";
        }
        if (read >= 12 && head[0] == 'R' && head[1] == 'I' && head[2] == 'F' && head[3] == 'F'
                && head[8] == 'W' && head[9] == 'E' && head[10] == 'B' && head[11] == 'P') {
            return "webp";
        }
        return null;
    }
}
