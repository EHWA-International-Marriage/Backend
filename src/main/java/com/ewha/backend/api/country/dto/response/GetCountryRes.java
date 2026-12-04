package com.ewha.backend.api.country.dto.response;

import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.country.ConsultAvailability;

public record GetCountryRes(
        Country country,
        String name,
        ConsultAvailability status
) {
}
