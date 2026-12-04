package com.ewha.backend.support;

import java.util.Map;
import java.util.UUID;

import jakarta.servlet.http.Cookie;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.ewha.backend._core.infrastructure.servlet.AuthCookieManager;
import com.ewha.backend.api.auth.service.TokenService;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.repository.UserRepository;

import tools.jackson.databind.json.JsonMapper;

/**
 * 컨트롤러 통합 테스트 공통 설정. 테스트가 끝나면 DB를 되돌린다.
 */
@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureRestDocs
@ActiveProfiles("test")
@Transactional
public abstract class ControllerTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JsonMapper jsonMapper;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    private TokenService tokenService;

    // 요청 횟수 제한이 테스트끼리 섞이지 않게 한다
    private final String ip = UUID.randomUUID().toString();

    protected User saveUser(String loginId, Role role) {
        return userRepository.save(UserFixture.create(loginId, role));
    }

    protected Cookie login(User user) {
        return new Cookie(
                AuthCookieManager.ACCESS_TOKEN,
                tokenService.issue(user.getId(), user.getRole()).accessToken().value()
        );
    }

    protected MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder builder, Map<String, ?> body) {
        return builder
                .with(request -> {
                    request.setRemoteAddr(ip);
                    return request;
                })
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(body));
    }
}
