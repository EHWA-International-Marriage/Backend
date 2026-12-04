package com.ewha.backend.api.country.controller;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.CommonResult;
import com.ewha.backend._core.dto.ListResult;
import com.ewha.backend.api.country.dto.request.UpdateCountryReq;
import com.ewha.backend.api.country.dto.response.GetCountryRes;
import com.ewha.backend.api.country.service.CountryService;
import com.ewha.backend.entity._common.Country;

@RestController
@RequiredArgsConstructor
public class CountryController {

    private final CountryService countryService;

    // 국가별 상담 가능 상태
    @GetMapping("/countries")
    public ResponseEntity<ListResult<GetCountryRes>> getCountries() {
        return ApiResponse.ok(countryService.getCountries());
    }

    // 상태 변경 (관리자)
    @PatchMapping("/admin/countries/{country}")
    public ResponseEntity<CommonResult> updateCountry(
            @PathVariable Country country,
            @RequestBody @Valid UpdateCountryReq req
    ) {
        countryService.updateCountry(country, req);
        return ApiResponse.ok();
    }
}
