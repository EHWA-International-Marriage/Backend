package com.ewha.backend.api.auth.dto.response;

/**
 * @param secret 인증 앱에 직접 입력할 키
 * @param uri    QR 코드로 보여줄 주소
 */
public record CreateOtpRes(
        String secret,
        String uri
) {

    // 키가 로그에 찍히지 않게 한다
    @Override
    public String toString() {
        return "CreateOtpRes[]";
    }
}
