package com.ewha.backend.api.showcase.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.PageResult;
import com.ewha.backend._core.dto.SingleResult;
import com.ewha.backend.api.showcase.dto.response.GetShowcaseListRes;
import com.ewha.backend.api.showcase.dto.response.GetShowcaseRes;
import com.ewha.backend.api.showcase.service.ShowcaseService;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.showcase.ShowcaseType;

@RestController
@RequestMapping("/showcases")
@RequiredArgsConstructor
public class ShowcaseController {

    private final ShowcaseService showcaseService;

    // 결혼스토리·성혼커플 목록
    @GetMapping
    public ResponseEntity<PageResult<GetShowcaseListRes>> searchShowcases(
            @RequestParam(required = false) ShowcaseType type,
            @RequestParam(required = false) Country country,
            Pageable pageable
    ) {
        return ApiResponse.ok(showcaseService.searchShowcases(type, country, pageable));
    }

    // 상세
    @GetMapping("/{slug}")
    public ResponseEntity<SingleResult<GetShowcaseRes>> getShowcase(@PathVariable String slug) {
        return ApiResponse.ok(showcaseService.getShowcase(slug));
    }
}
