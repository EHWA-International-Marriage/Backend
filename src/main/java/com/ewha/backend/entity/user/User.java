package com.ewha.backend.entity.user;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.ewha.backend._core.infrastructure.converter.AESConverter;
import com.ewha.backend.entity._common.BaseTimeEntity;
import com.ewha.backend.entity._common.Country;

@Entity
@Getter
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseTimeEntity {

    @Column(nullable = false, unique = true, length = 30)
    private String loginId;

    @Column(nullable = false, length = 60)
    private String password;

    // 2단계 인증 키. 설정하지 않았으면 null
    @Convert(converter = AESConverter.class)
    private String otpSecret;

    @Column(nullable = false, length = 50)
    private String name;

    @Convert(converter = AESConverter.class)
    @Column(nullable = false)
    private String phone;

    @Column(nullable = false, unique = true, length = 64, columnDefinition = "char(64)")
    private String phoneHash;

    @Convert(converter = AESConverter.class)
    @Column(nullable = false, length = 500)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
    private Country country;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
    private UserStatus status;

    private Instant withdrawnAt;

    private User(
            String loginId,
            String password,
            String name,
            String phone,
            String phoneHash,
            String email,
            Country country
    ) {
        this.loginId = loginId;
        this.password = password;
        this.name = name;
        this.phone = phone;
        this.phoneHash = phoneHash;
        this.email = email;
        this.country = country;
        this.role = Role.USER;
        this.status = UserStatus.ACTIVE;
    }

    /**
     * @param password 해시된 비밀번호
     */
    public static User of(
            String loginId,
            String password,
            String name,
            String phone,
            String phoneHash,
            String email,
            Country country
    ) {
        return new User(loginId, password, name, phone, phoneHash, email, country);
    }

    public void updateProfile(String name, String phone, String phoneHash, String email, Country country) {
        this.name = name;
        this.phone = phone;
        this.phoneHash = phoneHash;
        this.email = email;
        this.country = country;
    }

    /**
     * @param password 해시된 비밀번호
     */
    public void changePassword(String password) {
        this.password = password;
    }

    /**
     * 탈퇴하면 개인정보를 바로 지운다. 작성한 글과의 연결을 위해 행은 남긴다.
     */
    public void withdraw(Instant now) {
        String anonymous = "withdrawn-" + getId(); // 아이디에 쓸 수 없는 문자(-)를 넣어 다른 회원과 겹치지 않게 한다
        this.loginId = anonymous;
        this.phoneHash = anonymous;
        this.name = "탈퇴한 회원";
        this.password = "";
        this.otpSecret = null;
        this.phone = "";
        this.email = "";
        this.country = Country.UNDECIDED;
        this.status = UserStatus.WITHDRAWN;
        this.withdrawnAt = now;
    }

    public void changeStatus(UserStatus status) {
        this.status = status;
    }

    public void enableOtp(String otpSecret) {
        this.otpSecret = otpSecret;
    }

    public boolean isOtpEnabled() {
        return otpSecret != null;
    }

    /**
     * 토큰에 넣을 권한. 관리자도 2단계 인증을 설정하기 전에는 관리자 기능을 쓸 수 없다.
     */
    public Role getTokenRole() {
        return role == Role.ADMIN && !isOtpEnabled() ? Role.USER : role;
    }

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }
}
