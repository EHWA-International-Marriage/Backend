package com.ewha.backend.entity.admin;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.ewha.backend.entity._common.BaseTimeEntity;
import com.ewha.backend.entity.user.User;

/**
 * 관리자가 개인정보를 조회하거나 데이터를 바꾼 기록.
 */
@Entity
@Getter
@Table(name = "admin_logs")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AdminLog extends BaseTimeEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50, columnDefinition = "varchar(50)")
    private AdminAction action;

    @Column(nullable = false)
    private Long targetId;

    @Column(nullable = false, length = 45)
    private String ip;

    private AdminLog(User user, AdminAction action, long targetId, String ip) {
        this.user = user;
        this.action = action;
        this.targetId = targetId;
        this.ip = ip;
    }

    public static AdminLog of(User user, AdminAction action, long targetId, String ip) {
        return new AdminLog(user, action, targetId, ip);
    }
}
