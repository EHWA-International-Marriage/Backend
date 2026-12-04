package com.ewha.backend.api.consult.controller;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.CommonResult;
import com.ewha.backend._core.dto.PageResult;
import com.ewha.backend._core.dto.SingleResult;
import com.ewha.backend.api.consult.dto.request.UpdateConsultReq;
import com.ewha.backend.api.consult.dto.response.GetAdminConsultListRes;
import com.ewha.backend.api.consult.dto.response.GetAdminConsultRes;
import com.ewha.backend.api.consult.service.AdminConsultService;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.consult.ConsultStatus;

@RestController
@RequestMapping("/admin/consults")
@RequiredArgsConstructor
public class AdminConsultController {

    private final AdminConsultService adminConsultService;

    // 접수 목록
    @GetMapping
    public ResponseEntity<PageResult<GetAdminConsultListRes>> searchConsults(
            @RequestParam(required = false) ConsultStatus status,
            @RequestParam(required = false) Country country,
            Pageable pageable
    ) {
        return ApiResponse.ok(adminConsultService.searchConsults(status, country, pageable));
    }

    // 접수 상세
    @GetMapping("/{id}")
    public ResponseEntity<SingleResult<GetAdminConsultRes>> getConsult(@PathVariable long id) {
        return ApiResponse.ok(adminConsultService.getConsult(id));
    }

    // 상태·메모 수정
    @PatchMapping("/{id}")
    public ResponseEntity<CommonResult> updateConsult(@PathVariable long id, @RequestBody @Valid UpdateConsultReq req) {
        adminConsultService.updateConsult(id, req);
        return ApiResponse.ok();
    }

    // 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<CommonResult> deleteConsult(@PathVariable long id) {
        adminConsultService.deleteConsult(id);
        return ApiResponse.ok();
    }
}
