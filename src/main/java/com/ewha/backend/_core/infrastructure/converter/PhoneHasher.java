package com.ewha.backend._core.infrastructure.converter;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

import com.ewha.backend._core.config.properties.SecurityProperties;

/**
 * 암호화된 연락처는 검색할 수 없으므로, 중복 확인용 해시(HMAC-SHA256)를 만든다. 키는 AES 키에서 따로 파생한다.
 */
@Component
public class PhoneHasher {

    private static final String ALGORITHM = "HmacSHA256";

    private final byte[] key;

    public PhoneHasher(SecurityProperties securityProperties) {
        this.key = hmac(Base64.getDecoder().decode(securityProperties.encryption().aesKey()), "phone-hash");
    }

    public String hash(String phone) {
        return HexFormat.of().formatHex(hmac(key, phone));
    }

    private static byte[] hmac(byte[] key, String value) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(key, ALGORITHM));
            return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("연락처 해시 생성에 실패했습니다.", e);
        }
    }
}
