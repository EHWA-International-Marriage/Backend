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

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }
}
