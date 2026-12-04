package com.ewha.backend._core.config;

import java.time.Duration;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.filter.ShallowEtagHeaderFilter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.mvc.WebContentInterceptor;

/**
 * 누가 봐도 내용이 같은 공개 API만 브라우저와 CDN에 잠시 저장한다. 나머지는 저장하지 않는다(Spring Security 기본값).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final Duration MAX_AGE = Duration.ofMinutes(1);

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        WebContentInterceptor interceptor = new WebContentInterceptor();
        interceptor.setCacheControl(CacheControl.maxAge(MAX_AGE).cachePublic());
        registry
                .addInterceptor(interceptor)
                .addPathPatterns("/showcases/**", "/countries", "/sitemap.xml", "/redirects");
    }

    @Bean
    public FilterRegistrationBean<ShallowEtagHeaderFilter> etagFilter() {
        FilterRegistrationBean<ShallowEtagHeaderFilter> registration = new FilterRegistrationBean<>(
                new ShallowEtagHeaderFilter()
        );
        registration.addUrlPatterns("/showcases/*", "/countries", "/sitemap.xml", "/redirects");
        return registration;
    }
}
