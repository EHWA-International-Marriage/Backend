package com.ewha.backend.api.user.dto.request;

import jakarta.validation.constraints.NotNull;

import com.ewha.backend.entity.user.UserStatus;

/**
 * @param status ACTIVE 또는 SUSPENDED
 */
public record UpdateUserStatusReq(@NotNull(message = "상태를 선택해주세요.") UserStatus status) {
}
