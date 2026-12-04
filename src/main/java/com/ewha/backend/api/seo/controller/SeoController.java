package com.ewha.backend.api.seo.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ewha.backend._core.dto.ApiResponse;
import com.ewha.backend._core.dto.ListResult;
import com.ewha.backend.api.seo.dto.response.RedirectRes;
import com.ewha.backend.api.seo.service.SeoService;

@RestController
@RequiredArgsConstructor
public class SeoController {

    private final SeoService seoService;

    // 사이트맵. 검색엔진이 읽는 XML이라 공통 응답 형식을 쓰지 않는다
    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String getSitemap() {
        return seoService.getSitemap();
    }

    // 이전 주소 → 새 주소 목록
    @GetMapping("/redirects")
    public ResponseEntity<ListResult<RedirectRes>> getRedirects() {
        return ApiResponse.ok(seoService.getRedirects());
    }
}
