package com.ewha.backend.entity.file;

import java.util.Arrays;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import lombok.Getter;

/**
 * 업로드할 수 있는 파일 종류. 확장자와 파일 내용의 첫 부분이 모두 맞아야 한다.
 */
@Getter
public enum FileType {

    JPEG("image/jpeg", "FFD8FF", "jpg", "jpeg"),
    PNG("image/png", "89504E47", "png"),
    WEBP("image/webp", "52494646", "webp"),
    PDF("application/pdf", "25504446", "pdf"),
    OFFICE_OLD("application/octet-stream", "D0CF11E0", "hwp", "doc", "xls"),
    OFFICE("application/octet-stream", "504B0304", "hwpx", "docx", "xlsx");

    private final String      contentType;
    private final byte[]      signature;
    private final Set<String> extensions;

    FileType(String contentType, String signature, String... extensions) {
        this.contentType = contentType;
        this.signature = HexFormat.of().parseHex(signature);
        this.extensions = Set.of(extensions);
    }

    public static Optional<FileType> find(String extension, byte[] content) {
        if (extension == null) {
            return Optional.empty();
        }
        return Arrays
                .stream(values())
                .filter(type -> type.extensions.contains(extension.toLowerCase(Locale.ROOT)))
                .filter(type -> type.matches(content))
                .findFirst();
    }

    public boolean isImage() {
        return contentType.startsWith("image/");
    }

    private boolean matches(byte[] content) {
        return content.length >= signature.length && Arrays
                .equals(signature, 0, signature.length, content, 0, signature.length);
    }
}
