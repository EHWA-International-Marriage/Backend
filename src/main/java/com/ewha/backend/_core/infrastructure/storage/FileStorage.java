package com.ewha.backend._core.infrastructure.storage;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.ewha.backend._core.config.properties.S3Properties;
import com.ewha.backend._core.exception.ApiException;

import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileStorage {

    private static final Duration DOWNLOAD_EXPIRATION = Duration.ofMinutes(10);

    private final S3Client     s3Client;
    private final S3Presigner  s3Presigner;
    private final S3Properties properties;

    public void upload(String key, byte[] content, String contentType) {
        if (!StringUtils.hasText(properties.bucket())) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "파일 저장소가 설정되지 않았습니다.");
        }
        s3Client
                .putObject(
                        request -> request.bucket(properties.bucket()).key(key).contentType(contentType),
                        RequestBody.fromBytes(content)
                );
    }

    /**
     * 실패해도 사용자 요청은 성공으로 처리하고 로그만 남긴다.
     */
    public void delete(String key) {
        try {
            s3Client.deleteObject(request -> request.bucket(properties.bucket()).key(key));
        } catch (SdkException e) {
            log.error("[S3] 파일 삭제 실패 key={}", key, e);
        }
    }

    public String getPublicUrl(String key) {
        return properties.publicUrl() + "/" + key;
    }

    /**
     * 잠시 동안만 열리는 다운로드 주소.
     */
    public String getDownloadUrl(String key, String fileName) {
        String disposition = ContentDisposition
                .attachment()
                .filename(fileName, StandardCharsets.UTF_8)
                .build()
                .toString();
        return s3Presigner
                .presignGetObject(
                        presign -> presign
                                .signatureDuration(DOWNLOAD_EXPIRATION)
                                .getObjectRequest(
                                        request -> request
                                                .bucket(properties.bucket())
                                                .key(key)
                                                .responseContentDisposition(disposition)
                                )
                )
                .url()
                .toString();
    }
}
