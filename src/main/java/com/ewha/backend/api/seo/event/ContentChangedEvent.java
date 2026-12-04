package com.ewha.backend.api.seo.event;

import java.util.List;

/**
 * 검색에 노출되는 글이 등록·수정·삭제됨.
 *
 * @param paths 프론트 사이트 경로
 */
public record ContentChangedEvent(List<String> paths) {

    public static ContentChangedEvent of(String path) {
        return new ContentChangedEvent(List.of(path));
    }
}
