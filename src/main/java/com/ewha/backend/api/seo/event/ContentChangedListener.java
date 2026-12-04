package com.ewha.backend.api.seo.event;

import lombok.RequiredArgsConstructor;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import com.ewha.backend._core.infrastructure.client.SiteClient;

/**
 * 저장이 끝난 뒤 따로 실행해, 외부 서비스가 느려도 관리자 화면이 기다리지 않게 한다.
 */
@Component
@RequiredArgsConstructor
public class ContentChangedListener {

    private final SiteClient siteClient;

    @Async
    @TransactionalEventListener(fallbackExecution = true)
    public void handle(ContentChangedEvent event) {
        siteClient.rebuildSite();
        siteClient.notifySearchEngines(event.paths());
    }
}
