package com.ewha.backend.api.showcase.service;

import java.text.Normalizer;
import java.time.Clock;
import java.util.Map;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ewha.backend.api.file.service.FileService;
import com.ewha.backend.api.showcase.dto.response.GetShowcaseListRes;
import com.ewha.backend.api.showcase.dto.response.GetShowcaseRes;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.showcase.Showcase;
import com.ewha.backend.entity.showcase.ShowcaseType;
import com.ewha.backend.entity.showcase.repository.ShowcaseQueryRepository;
import com.ewha.backend.entity.showcase.repository.ShowcaseRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShowcaseService {

    private final ShowcaseRepository      showcaseRepository;
    private final ShowcaseQueryRepository showcaseQueryRepository;
    private final FileService             fileService;
    private final Clock                   clock;

    public Page<GetShowcaseListRes> searchShowcases(ShowcaseType type, Country country, Pageable pageable) {
        Page<Showcase> showcases = showcaseQueryRepository.searchPublished(type, country, clock.instant(), pageable);
        Map<Long, String> thumbnails = fileService
                .getShowcaseThumbnails(showcases.getContent().stream().map(Showcase::getId).toList());
        return showcases.map(showcase -> GetShowcaseListRes.of(showcase, thumbnails.get(showcase.getId())));
    }

    public GetShowcaseRes getShowcase(String slug) {
        Showcase showcase = showcaseRepository
                .getPublished(Normalizer.normalize(slug, Normalizer.Form.NFC), clock.instant());
        return GetShowcaseRes.of(showcase, fileService.getShowcaseFiles(showcase.getId()));
    }
}
