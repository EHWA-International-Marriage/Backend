package com.ewha.backend.entity.user;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.ewha.backend.entity._common.BaseTimeEntity;

@Entity
@Getter
@Table(name = "terms_agreements", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "type", "version"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TermsAgreement extends BaseTimeEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30, columnDefinition = "varchar(30)")
    private TermsType type;

    @Column(nullable = false, length = 20)
    private String version;

    @Column(nullable = false)
    private boolean agreed;

    private Instant agreedAt;

    private TermsAgreement(User user, TermsType type, boolean agreed, Instant now) {
        this.user = user;
        this.type = type;
        this.version = type.getVersion();
        this.agreed = agreed;
        this.agreedAt = agreed ? now : null;
    }

    public static TermsAgreement of(User user, TermsType type, boolean agreed, Instant now) {
        return new TermsAgreement(user, type, agreed, now);
    }
}
