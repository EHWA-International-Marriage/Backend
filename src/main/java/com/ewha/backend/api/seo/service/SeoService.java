package com.ewha.backend.api.seo.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

import lombok.RequiredArgsConstructor;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ewha.backend._core.config.properties.SiteProperties;
import com.ewha.backend.api.seo.dto.response.RedirectRes;
import com.ewha.backend.api.seo.event.ContentChangedEvent;
import com.ewha.backend.entity.seo.repository.SeoQueryRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SeoService {

    private static final Duration RESERVATION_INTERVAL = Duration.ofMinutes(5);

    private final SeoQueryRepository        seoQueryRepository;
    private final SiteProperties            siteProperties;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock                     clock;

    public String getSitemap() {
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
                .append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        findPages(clock.instant())
                .forEach(
                        page -> xml
                                .append("  <url><loc>")
                                .append(siteProperties.baseUrl())
                                .append(page.path())
                                .append("</loc><lastmod>")
                                .append(page.modifiedAt())
                                .append("</lastmod></url>\n")
                );
        return xml.append("</urlset>\n").toString();
    }

    public List<RedirectRes> getRedirects() {
        Instant now = clock.instant();
        return Stream
                .concat(
                        seoQueryRepository
                                .findShowcaseRedirects(now)
                                .stream()
                                .map(
                                        redirect -> new RedirectRes(
                                                ContentPath.of(redirect.type(), redirect.oldSlug()),
                                                ContentPath.of(redirect.type(), redirect.newSlug())
                                        )
                                ),
                        seoQueryRepository
                                .findBoardRedirects(now)
                                .stream()
                                .map(
                                        redirect -> new RedirectRes(
                                                ContentPath.of(redirect.type(), redirect.oldSlug()),
                                                ContentPath.of(redirect.type(), redirect.newSlug())
                                        )
                                )
                )
                .toList();
    }

    /**
     * 예약한 시각이 되어 새로 공개된 글을 5분마다 찾아 알린다.
     */
    @Scheduled(cron = "0 */5 * * * *")
    public void notifyReservedContents() {
        Instant now = clock.instant();
        Instant from = now.minus(RESERVATION_INTERVAL);
        List<String> paths = findPages(now)
                .filter(page -> page.publishedAt().isAfter(from) && page.publishedAt().isAfter(page.updatedAt()))
                .map(Page::path)
                .toList();
        if (!paths.isEmpty()) {
            eventPublisher.publishEvent(new ContentChangedEvent(paths));
        }
    }

    private Stream<Page> findPages(Instant now) {
        return Stream
                .concat(
                        seoQueryRepository
                                .findShowcases(now)
                                .stream()
                                .map(
                                        content -> new Page(
                                                ContentPath.of(content.type(), content.slug()),
                                                content.publishedAt(),
                                                content.updatedAt()
                                        )
                                ),
                        seoQueryRepository
                                .findBoards(now)
                                .stream()
                                .map(
                                        content -> new Page(
                                                ContentPath.of(content.type(), content.slug()),
                                                content.publishedAt(),
                                                content.updatedAt()
                                        )
                                )
                );
    }

    private record Page(
            String path,
            Instant publishedAt,
            Instant updatedAt
    ) {

        // 예약 글은 저장한 시각이 아니라 공개된 시각에 바뀐 것으로 본다
        Instant modifiedAt() {
            return publishedAt.isAfter(updatedAt) ? publishedAt : updatedAt;
        }
    }
}
