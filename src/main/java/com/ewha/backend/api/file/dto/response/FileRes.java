package com.ewha.backend.api.file.dto.response;

/**
 * @param url 이미지는 고정 주소, 그 외 파일은 잠시 동안만 열리는 다운로드 주소
 */
public record FileRes(
        long id,
        String name,
        String url,
        long size
) {
}
