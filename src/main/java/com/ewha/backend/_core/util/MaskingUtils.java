package com.ewha.backend._core.util;

/**
 * 응답에 내보내는 개인정보를 가린다.
 */
public final class MaskingUtils {

    private MaskingUtils() {
    }

    /**
     * 홍길동 → 홍**
     */
    public static String name(String name) {
        return name.substring(0, name.offsetByCodePoints(0, 1)) + "**";
    }

    /**
     * 01012345678 → 010-****-5678, +84912345678 → +849****5678
     */
    public static String phone(String phone) {
        if (phone.length() < 7) {
            return "****";
        }
        if (phone.startsWith("+")) {
            return phone.substring(0, 4) + "****" + phone.substring(phone.length() - 4);
        }
        return phone.substring(0, 3) + "-****-" + phone.substring(phone.length() - 4);
    }

    /**
     * hong@example.com → ho***@example.com
     */
    public static String email(String email) {
        int at = email.indexOf('@');
        if (at < 0) {
            return "***";
        }
        return email.substring(0, Math.min(2, at)) + "***" + email.substring(at);
    }
}
