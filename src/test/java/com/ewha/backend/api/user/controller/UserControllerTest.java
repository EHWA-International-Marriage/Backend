package com.ewha.backend.api.user.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;
import static org.springframework.restdocs.request.RequestDocumentation.queryParameters;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.Cookie;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.ewha.backend._core.infrastructure.servlet.AuthCookieManager;
import com.ewha.backend.api.auth.service.TokenService;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.TermsAgreement;
import com.ewha.backend.entity.user.TermsType;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.repository.TermsAgreementRepository;
import com.ewha.backend.entity.user.repository.UserRepository;
import com.ewha.backend.support.ApiDocumentUtils;
import com.ewha.backend.support.UserFixture;

import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureRestDocs
@ActiveProfiles("test")
@Transactional
class UserControllerTest {

    private static final String LOGIN_ID = "new_user1";
    private static final String PHONE    = "010-1234-5678";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JsonMapper jsonMapper;

    @Autowired
    UserRepository userRepository;

    @Autowired
    TermsAgreementRepository termsAgreementRepository;

    @Autowired
    TokenService tokenService;

    @Autowired
    EntityManager entityManager;

    @Test
    @DisplayName("회원가입하면 비밀번호는 해시, 연락처는 암호화해 저장하고 약관 동의를 남긴다")
    void createUser() throws Exception {
        signUp(Map.of())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").isNumber())
                .andDo(
                        document(
                                "user/create-user",
                                requestFields(
                                        fieldWithPath("loginId").description("아이디 (영문, 숫자, _ 3~30자)"),
                                        fieldWithPath("password").description("비밀번호 (영문, 숫자, 특수문자 6~64자)"),
                                        fieldWithPath("passwordConfirm").description("비밀번호 확인"),
                                        fieldWithPath("name").description("이름"),
                                        fieldWithPath("phone").description("휴대폰 번호 (- 포함 가능)"),
                                        fieldWithPath("email").description("이메일"),
                                        fieldWithPath("country").description("관심 국가"),
                                        fieldWithPath("agreements")
                                                .description("동의한 약관: SERVICE(필수), PRIVACY(필수), MARRIAGE_STANDARD(선택)")
                                ),
                                ApiDocumentUtils.dataFields(fieldWithPath("id").description("회원 ID"))
                        )
                );

        User user = userRepository.findByLoginId(LOGIN_ID).orElseThrow();
        assertThat(user.getPassword()).startsWith("$2");
        assertThat(user.getPhone()).isEqualTo("01012345678");
        assertThat(user.getRole()).isEqualTo(Role.USER);

        Object[] row = (Object[]) entityManager
                .createNativeQuery("select phone, email from users where id = :id")
                .setParameter("id", user.getId())
                .getSingleResult();
        assertThat((String) row[0]).doesNotContain("01012345678");
        assertThat((String) row[1]).doesNotContain("example.com");

        assertThat(termsAgreementRepository.findAll())
                .filteredOn(agreement -> agreement.getUser().getId().equals(user.getId()))
                .hasSize(3)
                .filteredOn(TermsAgreement::isAgreed)
                .extracting(TermsAgreement::getType)
                .containsExactlyInAnyOrder(TermsType.SERVICE, TermsType.PRIVACY);
    }

    @Test
    @DisplayName("이미 있는 아이디나 휴대폰 번호면 409")
    void duplicated() throws Exception {
        signUp(Map.of()).andExpect(status().isCreated());

        signUp(Map.of("phone", "010-9999-9999"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("이미 존재하는 아이디입니다."));
        signUp(Map.of("loginId", "other_user", "phone", "01012345678"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("이미 존재하는 휴대폰 번호입니다."));
    }

    @ParameterizedTest
    @CsvSource({"loginId, ab", "loginId, 한글아이디", "password, 12345", "password, 비밀번호입니다", "passwordConfirm, different1", "name, ' '", "phone, 02-123-4567", "email, not-email", "country, MARS"
    })
    @DisplayName("입력값이 잘못되면 400")
    void invalidInput(String field, String value) throws Exception {
        signUp(Map.of(field, value)).andExpect(status().isBadRequest());
        assertThat(userRepository.existsByLoginId(LOGIN_ID)).isFalse();
    }

    @Test
    @DisplayName("필수 약관에 동의하지 않으면 400")
    void requiredTerms() throws Exception {
        signUp(Map.of("agreements", List.of("SERVICE", "MARRIAGE_STANDARD")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("필수 약관에 동의해주세요."));
    }

    @Test
    @DisplayName("아이디 중복 확인")
    void getLoginIdAvailability() throws Exception {
        userRepository.save(UserFixture.create("taken_id", Role.USER));

        mockMvc
                .perform(get("/users/login-id-availability").queryParam("loginId", "taken_id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.available").value(false));
        mockMvc
                .perform(get("/users/login-id-availability").queryParam("loginId", "free_id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.available").value(true))
                .andDo(
                        document(
                                "user/get-login-id-availability",
                                queryParameters(parameterWithName("loginId").description("확인할 아이디")),
                                ApiDocumentUtils.dataFields(fieldWithPath("available").description("사용 가능 여부"))
                        )
                );
    }

    @Test
    @DisplayName("내 정보 조회. 로그인하지 않으면 401")
    void getMe() throws Exception {
        User user = userRepository.save(UserFixture.create("me_user", Role.USER));
        String accessToken = tokenService.issue(user.getId(), user.getRole()).accessToken().value();

        mockMvc
                .perform(get("/auth/me").cookie(new Cookie(AuthCookieManager.ACCESS_TOKEN, accessToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.loginId").value("me_user"))
                .andDo(
                        document(
                                "user/get-me",
                                ApiDocumentUtils
                                        .dataFields(
                                                fieldWithPath("id").description("회원 ID"),
                                                fieldWithPath("loginId").description("아이디"),
                                                fieldWithPath("name").description("이름"),
                                                fieldWithPath("country").description("관심 국가"),
                                                fieldWithPath("role").description("권한: USER, ADMIN")
                                        )
                        )
                );
        mockMvc.perform(get("/auth/me")).andExpect(status().isUnauthorized());
    }

    private ResultActions signUp(Map<String, Object> overrides) throws Exception {
        Map<String, Object> body = new HashMap<>(
                Map
                        .of(
                                "loginId",
                                LOGIN_ID,
                                "password",
                                "password1!",
                                "passwordConfirm",
                                "password1!",
                                "name",
                                "홍길동",
                                "phone",
                                PHONE,
                                "email",
                                "test@example.com",
                                "country",
                                "UZBEKISTAN",
                                "agreements",
                                List.of("SERVICE", "PRIVACY")
                        )
        );
        body.putAll(overrides);
        return mockMvc
                .perform(
                        post("/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonMapper.writeValueAsString(body))
                );
    }
}
