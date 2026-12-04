package com.ewha.backend.api.auth.service;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.OptionalLong;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

/**
 * 인증 앱(Google Authenticator 등)의 6자리 코드를 만들고 확인한다. RFC 6238(SHA-1, 30초).
 */
@Component
@RequiredArgsConstructor
public class TotpProvider {

    private static final String ALGORITHM    = "HmacSHA1";
    private static final String BASE32       = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
    private static final int    SECRET_CHARS = 32; // 160bit
    private static final int    STEP_SECONDS = 30;

    private final Clock        clock;
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * 인증 앱에 등록할 키 (Base32).
     */
    public String createSecret() {
        StringBuilder secret = new StringBuilder(SECRET_CHARS);
        for (int i = 0; i < SECRET_CHARS; i++) {
            secret.append(BASE32.charAt(secureRandom.nextInt(BASE32.length())));
        }
        return secret.toString();
    }

    /**
     * 코드가 맞으면 그 코드의 시간 구간 번호를 돌려준다. 휴대폰 시계 오차를 고려해 앞뒤 30초까지 허용한다.
     */
    public OptionalLong findStep(String secret, String code) {
        long now = clock.instant().getEpochSecond() / STEP_SECONDS;
        for (long step = now - 1; step <= now + 1; step++) {
            if (MessageDigest.isEqual(bytes(createCode(secret, step)), bytes(code))) {
                return OptionalLong.of(step);
            }
        }
        return OptionalLong.empty();
    }

    String createCode(String secret, long step) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(decodeBase32(secret), ALGORITHM));
            byte[] hash = mac.doFinal(ByteBuffer.allocate(Long.BYTES).putLong(step).array());
            int offset = hash[hash.length - 1] & 0xF;
            int number = ByteBuffer.wrap(hash, offset, Integer.BYTES).getInt() & 0x7FFFFFFF;
            return String.format("%06d", number % 1_000_000);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("인증 코드 생성에 실패했습니다.", e);
        }
    }

    private static byte[] decodeBase32(String value) {
        ByteBuffer result = ByteBuffer.allocate(value.length() * 5 / 8);
        int buffer = 0;
        int bits = 0;
        for (char c : value.toCharArray()) {
            buffer = (buffer << 5 | BASE32.indexOf(c)) & 0xFFF;
            bits += 5;
            if (bits >= 8) {
                bits -= 8;
                result.put((byte) (buffer >> bits));
            }
        }
        return result.array();
    }

    private static byte[] bytes(String value) {
        return value.getBytes(StandardCharsets.UTF_8);
    }
}
