package com.ewha.backend.api.showcase.controller;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.CommonResult;
import com.ewha.backend._core.dto.PageResult;
import com.ewha.backend._core.dto.SingleResult;
import com.ewha.backend._core.dto.response.CreateRes;
import com.ewha.backend.api.showcase.dto.request.SaveShowcaseReq;
import com.ewha.backend.api.showcase.dto.response.GetAdminShowcaseListRes;
import com.ewha.backend.api.showcase.dto.response.GetAdminShowcaseRes;
import com.ewha.backend.api.showcase.service.AdminShowcaseService;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.showcase.ShowcaseType;

@RestController
@RequestMapping("/admin/showcases")
@RequiredArgsConstructor
public class AdminShowcaseController {

    private final AdminShowcaseService adminShowcaseService;

    // 전체 목록 (임시저장·예약 포함)
    @GetMapping
    public ResponseEntity<PageResult<GetAdminShowcaseListRes>> searchShowcases(
            @RequestParam(required = false) ShowcaseType type,
            @RequestParam(required = false) Country country,
            Pageable pageable
    ) {
        return ApiResponse.ok(adminShowcaseService.searchShowcases(type, country, pageable));
    }

    // 상세
    @GetMapping("/{id}")
    public ResponseEntity<SingleResult<GetAdminShowcaseRes>> getShowcase(@PathVariable long id) {
        return ApiResponse.ok(adminShowcaseService.getShowcase(id));
    }

    // 등록
    @PostMapping
    public ResponseEntity<SingleResult<CreateRes>> createShowcase(@RequestBody @Valid SaveShowcaseReq req) {
        return ApiResponse.create(adminShowcaseService.createShowcase(req));
    }

    // 수정
    @PutMapping("/{id}")
    public ResponseEntity<CommonResult> updateShowcase(@PathVariable long id, @RequestBody @Valid SaveShowcaseReq req) {
        adminShowcaseService.updateShowcase(id, req);
        return ApiResponse.ok();
    }

    // 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<CommonResult> deleteShowcase(@PathVariable long id) {
        adminShowcaseService.deleteShowcase(id);
        return ApiResponse.ok();
    }
}
