package com.ewha.backend.support;

import java.util.UUID;

import org.springframework.test.util.ReflectionTestUtils;

import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.UserStatus;

public final class UserFixture {

    private UserFixture() {
    }

    public static User create(String loginId, String encodedPassword) {
        String uniqueHash = UUID.randomUUID().toString();
        return User
                .of(
                        loginId,
                        encodedPassword,
                        "홍길동",
                        "01000000000",
                        uniqueHash,
                        "test@example.com",
                        Country.UZBEKISTAN
                );
    }

    public static User create(String loginId, Role role) {
        User user = create(loginId, "encoded");
        ReflectionTestUtils.setField(user, "role", role);
        if (role == Role.ADMIN) {
            user.enableOtp("OTPSECRET");
        }
        return user;
    }

    public static User createAdminWithoutOtp(String loginId, String encodedPassword) {
        User user = create(loginId, encodedPassword);
        ReflectionTestUtils.setField(user, "role", Role.ADMIN);
        return user;
    }

    public static void changeStatus(User user, UserStatus status) {
        ReflectionTestUtils.setField(user, "status", status);
    }
}
