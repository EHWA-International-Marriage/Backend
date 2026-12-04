package com.ewha.backend.api.country.dto.request;

import jakarta.validation.constraints.NotNull;

import com.ewha.backend.entity.country.ConsultAvailability;

public record UpdateCountryReq(@NotNull(message = "상태를 선택해주세요.") ConsultAvailability status) {
}
