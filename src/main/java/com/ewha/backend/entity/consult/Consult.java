package com.ewha.backend.entity.consult;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.ewha.backend._core.infrastructure.converter.AESConverter;
import com.ewha.backend.entity._common.BaseTimeEntity;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.user.User;

@Entity
@Getter
@Table(name = "consults", indexes = @Index(columnList = "status, created_at"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Consult extends BaseTimeEntity {

    // 비회원 신청이면 null
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 50)
    private String name;

    @Convert(converter = AESConverter.class)
    @Column(nullable = false)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
    private Country country;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
    private ConsultStatus status;

    @Column(columnDefinition = "text")
    private String adminMemo;

    @Column(nullable = false)
    private Instant privacyAgreedAt;

    private Consult(User user, String name, String phone, Country country, String content, Instant privacyAgreedAt) {
        this.user = user;
        this.name = name;
        this.phone = phone;
        this.country = country;
        this.content = content;
        this.status = ConsultStatus.RECEIVED;
        this.privacyAgreedAt = privacyAgreedAt;
    }

    /**
     * @param user 비회원이면 null
     */
    public static Consult of(
            User user,
            String name,
            String phone,
            Country country,
            String content,
            Instant privacyAgreedAt
    ) {
        return new Consult(user, name, phone, country, content, privacyAgreedAt);
    }

    public void changeStatus(ConsultStatus status) {
        this.status = status;
    }

    public void writeMemo(String adminMemo) {
        this.adminMemo = adminMemo;
    }
}
