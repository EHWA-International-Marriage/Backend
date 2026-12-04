package com.ewha.backend._core.infrastructure.html;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

/**
 * 본문 HTML에서 허용한 태그만 남긴다.
 */
@Component
public class HtmlSanitizer {

    // 상대 주소 링크를 허용하기 위한 기준 주소. 결과에는 남지 않는다
    private static final String BASE_URI      = "https://localhost/";
    private static final String YOUTUBE_EMBED = "https://www.youtube.com/embed/";

    private static final Safelist ADMIN = Safelist
            .relaxed()
            .addTags("hr", "figure", "figcaption", "iframe")
            .addAttributes("iframe", "src", "width", "height", "title", "allowfullscreen")
            .removeProtocols("img", "src", "http")
            .addEnforcedAttribute("a", "rel", "noopener")
            .preserveRelativeLinks(true);

    /**
     * 관리자가 쓴 본문. 이미지, 표, 유튜브 영상을 허용한다.
     */
    public String sanitizeAdmin(String html) {
        Document.OutputSettings settings = new Document.OutputSettings().prettyPrint(false);
        Document document = Jsoup.parseBodyFragment(Jsoup.clean(html, BASE_URI, ADMIN, settings));
        document.outputSettings(settings);
        for (Element iframe : document.select("iframe")) {
            if (!iframe.attr("src").startsWith(YOUTUBE_EMBED)) {
                iframe.remove();
            }
        }
        return document.body().html();
    }

    /**
     * 회원이 쓴 본문. 글자 꾸미기와 링크만 허용하고, 링크는 검색엔진이 따라가지 않게 한다.
     */
    public String sanitizeMember(String html) {
        return Jsoup.clean(html, "", Safelist.basic(), new Document.OutputSettings().prettyPrint(false));
    }

    public String toText(String html) {
        return Jsoup.parseBodyFragment(html).text();
    }
}
