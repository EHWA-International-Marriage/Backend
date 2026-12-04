package com.ewha.backend.api.showcase.service;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ewha.backend._core.exception.DuplicateException;
import com.ewha.backend._core.infrastructure.html.HtmlSanitizer;
import com.ewha.backend.api.admin.service.AdminLogService;
import com.ewha.backend.api.file.service.FileService;
import com.ewha.backend.api.seo.service.SlugService;
import com.ewha.backend.api.showcase.dto.request.SaveShowcaseReq;
import com.ewha.backend.api.showcase.dto.response.GetAdminShowcaseListRes;
import com.ewha.backend.api.showcase.dto.response.GetAdminShowcaseRes;
import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity._common.SeoMeta;
import com.ewha.backend.entity.admin.AdminAction;
import com.ewha.backend.entity.seo.SlugTarget;
import com.ewha.backend.entity.showcase.Showcase;
import com.ewha.backend.entity.showcase.ShowcaseType;
import com.ewha.backend.entity.showcase.repository.ShowcaseQueryRepository;
import com.ewha.backend.entity.showcase.repository.ShowcaseRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminShowcaseService {

    private final ShowcaseRepository      showcaseRepository;
    private final ShowcaseQueryRepository showcaseQueryRepository;
    private final FileService             fileService;
    private final SlugService             slugService;
    private final AdminLogService         adminLogService;
    private final HtmlSanitizer           htmlSanitizer;

    public Page<GetAdminShowcaseListRes> searchShowcases(ShowcaseType type, Country country, Pageable pageable) {
        return showcaseQueryRepository.searchAll(type, country, pageable).map(GetAdminShowcaseListRes::from);
    }

    public GetAdminShowcaseRes getShowcase(long id) {
        return GetAdminShowcaseRes.of(showcaseRepository.getById(id), fileService.getShowcaseFiles(id));
    }

    @Transactional
    public long createShowcase(SaveShowcaseReq req) {
        String slug = slugService.normalize(req.slug());
        validateSlug(slug, null);
        Showcase showcase = showcaseRepository
                .save(
                        Showcase
                                .of(
                                        req.type(),
                                        req.country(),
                                        req.visaType(),
                                        req.title(),
                                        req.summary(),
                                        htmlSanitizer.sanitizeAdmin(req.content()),
                                        req.result(),
                                        req.publishedAt(),
                                        slug,
                                        seoOf(req)
                                )
                );
        slugService.change(SlugTarget.SHOWCASE, showcase.getId(), null, slug);
        fileService.replaceShowcaseFiles(showcase, req.fileIds());
        adminLogService.record(AdminAction.SHOWCASE_CREATE, showcase.getId());
        return showcase.getId();
    }

    @Transactional
    public void updateShowcase(long id, SaveShowcaseReq req) {
        Showcase showcase = showcaseRepository.getById(id);
        String slug = slugService.normalize(req.slug());
        validateSlug(slug, id);
        slugService.change(SlugTarget.SHOWCASE, id, showcase.getSlug(), slug);
        showcase
                .update(
                        req.country(),
                        req.visaType(),
                        req.title(),
                        req.summary(),
                        htmlSanitizer.sanitizeAdmin(req.content()),
                        req.result(),
                        req.publishedAt(),
                        slug,
                        seoOf(req)
                );
        fileService.replaceShowcaseFiles(showcase, req.fileIds());
        adminLogService.record(AdminAction.SHOWCASE_UPDATE, id);
    }

    @Transactional
    public void deleteShowcase(long id) {
        Showcase showcase = showcaseRepository.getById(id);
        fileService.replaceShowcaseFiles(showcase, List.of());
        slugService.deleteAll(SlugTarget.SHOWCASE, id);
        showcaseRepository.delete(showcase);
        adminLogService.record(AdminAction.SHOWCASE_DELETE, id);
    }

    private void validateSlug(String slug, Long id) {
        showcaseRepository.findBySlug(slug).filter(showcase -> !showcase.getId().equals(id)).ifPresent(showcase -> {
            throw new DuplicateException("주소");
        });
    }

    private static SeoMeta seoOf(SaveShowcaseReq req) {
        return SeoMeta.of(req.metaTitle(), req.metaDescription(), req.ogImage());
    }
}
