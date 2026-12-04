package com.ewha.backend.api.consult.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.PageResult;
import com.ewha.backend._core.dto.SingleResult;
import com.ewha.backend._core.dto.response.CreateRes;
import com.ewha.backend.api.consult.dto.request.PostConsultReq;
import com.ewha.backend.api.consult.dto.response.GetConsultStatusRes;
import com.ewha.backend.api.consult.dto.response.GetMyConsultRes;
import com.ewha.backend.api.consult.service.ConsultService;

@RestController
@RequiredArgsConstructor
public class ConsultController {

    private final ConsultService consultService;

    // 상담 신청 (비회원 가능)
    @PostMapping("/consults")
    public ResponseEntity<SingleResult<CreateRes>> createConsult(
            @RequestBody @Valid PostConsultReq req,
            HttpServletRequest request
    ) {
        return ApiResponse.create(consultService.createConsult(req, request.getRemoteAddr()));
    }

    // 공개 접수 현황
    @GetMapping("/consults")
    public ResponseEntity<PageResult<GetConsultStatusRes>> getConsultStatuses(Pageable pageable) {
        return ApiResponse.ok(consultService.getConsultStatuses(pageable));
    }

    // 내 상담 목록
    @GetMapping("/auth/consults")
    public ResponseEntity<PageResult<GetMyConsultRes>> getMyConsults(Pageable pageable) {
        return ApiResponse.ok(consultService.getMyConsults(pageable));
    }

    // 내 상담 상세
    @GetMapping("/auth/consults/{id}")
    public ResponseEntity<SingleResult<GetMyConsultRes>> getMyConsult(@PathVariable long id) {
        return ApiResponse.ok(consultService.getMyConsult(id));
    }
}
