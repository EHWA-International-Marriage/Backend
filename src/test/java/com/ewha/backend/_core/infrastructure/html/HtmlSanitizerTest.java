package com.ewha.backend._core.infrastructure.html;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HtmlSanitizerTest {

    private final HtmlSanitizer sanitizer = new HtmlSanitizer();

    @Test
    @DisplayName("스크립트와 위험한 속성·주소는 지운다")
    void removeDangerous() {
        String result = sanitizer
                .sanitizeAdmin(
                        "<p onclick=\"x()\">본문</p><script>x()</script><a href=\"javascript:x()\">링크</a>" + "<img src=\"https://cdn.example.com/a.webp\" onerror=\"x()\">" + "<iframe src=\"https://evil.example/embed/\"></iframe>"
                );

        assertThat(result)
                .contains("<p>본문</p>", "<img src=\"https://cdn.example.com/a.webp\">")
                .doesNotContain("script", "onclick", "onerror", "iframe");
    }

    @Test
    @DisplayName("유튜브 영상과 사이트 내부 링크는 남긴다")
    void keepAllowed() {
        String result = sanitizer
                .sanitizeAdmin(
                        "<iframe src=\"https://www.youtube.com/embed/abc\"></iframe><a href=\"/cost-vn/\">비용</a>"
                );

        assertThat(result).contains("https://www.youtube.com/embed/abc", "href=\"/cost-vn/\"");
    }
}
