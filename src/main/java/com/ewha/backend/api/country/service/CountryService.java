package com.ewha.backend.api.country.service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ewha.backend._core.exception.BadRequestException;
import com.ewha.backend.api.admin.service.AdminLogService;
import com.ewha.backend.api.country.dto.request.UpdateCountryReq;
import com.ewha.backend.api.country.dto.response.GetCountryRes;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.admin.AdminAction;
import com.ewha.backend.entity.country.ConsultAvailability;
import com.ewha.backend.entity.country.CountryStatus;
import com.ewha.backend.entity.country.repository.CountryStatusRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CountryService {

    private final CountryStatusRepository countryStatusRepository;
    private final AdminLogService         adminLogService;

    public List<GetCountryRes> getCountries() {
        Map<Country, ConsultAvailability> statuses = countryStatusRepository
                .findAll()
                .stream()
                .collect(Collectors.toMap(CountryStatus::getCountry, CountryStatus::getStatus));
        return Arrays
                .stream(Country.values())
                .filter(country -> country != Country.UNDECIDED)
                .map(
                        country -> new GetCountryRes(
                                country,
                                country.getDisplayName(),
                                statuses.getOrDefault(country, ConsultAvailability.AVAILABLE)
                        )
                )
                .toList();
    }

    @Transactional
    public void updateCountry(Country country, UpdateCountryReq req) {
        if (country == Country.UNDECIDED) {
            throw new BadRequestException("상태를 바꿀 수 없는 국가입니다.");
        }
        CountryStatus status = countryStatusRepository
                .findByCountry(country)
                .orElseGet(() -> countryStatusRepository.save(CountryStatus.of(country, req.status())));
        status.changeStatus(req.status());
        adminLogService.record(AdminAction.COUNTRY_UPDATE, status.getId());
    }
}
