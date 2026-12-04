package com.ewha.backend.api.user.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.delete;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.patch;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.put;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;
import static org.springframework.restdocs.request.RequestDocumentation.queryParameters;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.Cookie;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.restdocs.payload.JsonFieldType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.ewha.backend._core.infrastructure.servlet.AuthCookieManager;
import com.ewha.backend.api.auth.dto.TokenPair;
import com.ewha.backend.api.auth.service.TokenService;
import com.ewha.backend.entity.auth.exception.InvalidTokenException;
import com.ewha.backend.entity.user.Role;
import com.ewha.backend.entity.user.TermsAgreement;
import com.ewha.backend.entity.user.TermsType;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.UserStatus;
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

    // 요청 횟수 제한이 테스트끼리 섞이지 않게 한다
    private final String ip = UUID.randomUUID().toString();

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
    PasswordEncoder passwordEncoder;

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
                                        fieldWithPath("phone").description("휴대폰 번호 (010-1234-5678 또는 +84912345678)"),
                                        fieldWithPath("email").description("이메일"),
                                        fieldWithPath("nationality").description("국적 (ISO 두 글자 코드, 예: KR)"),
                                        fieldWithPath("agreements")
                                                .description("동의한 약관: SERVICE(필수), PRIVACY(필수), MARRIAGE_STANDARD(선택)"),
                                        fieldWithPath("turnstileToken").description("Turnstile 토큰")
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
    @DisplayName("해외 번호로도 가입할 수 있다")
    void createUserWithForeignPhone() throws Exception {
        signUp(Map.of("phone", "+84912345678")).andExpect(status().isCreated());

        User user = userRepository.findByLoginId(LOGIN_ID).orElseThrow();
        mockMvc
                .perform(get("/auth/me").cookie(accessToken(user)))
                .andExpect(jsonPath("$.data.phone").value("+849****5678"));
    }

    @Test
    @DisplayName("한 시간에 10번 넘게 가입하면 429")
    void createUserLimit() throws Exception {
        signUp(Map.of()).andExpect(status().isCreated());
        for (int i = 0; i < 9; i++) {
            signUp(Map.of()).andExpect(status().isConflict());
        }
        signUp(Map.of()).andExpect(status().isTooManyRequests());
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
    @CsvSource({"loginId, ab", "loginId, 한글아이디", "password, 12345", "password, 비밀번호입니다", "passwordConfirm, different1", "name, ' '", "phone, 02-123-4567", "phone, +821012345678", "phone, +84-912", "email, not-email", "nationality, XX", "nationality, kr"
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
                                                fieldWithPath("phone").description("가린 휴대폰 번호"),
                                                fieldWithPath("email").description("가린 이메일"),
                                                fieldWithPath("nationality").description("국적 (ISO 두 글자 코드, 예: KR)"),
                                                fieldWithPath("role").description("권한: USER, ADMIN"),
                                                fieldWithPath("otpEnabled").description("2단계 인증 설정 여부")
                                        )
                        )
                );
        mockMvc.perform(get("/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("보낸 항목만 수정하고, 응답에서는 연락처를 가린다")
    void updateMe() throws Exception {
        User user = userRepository.save(UserFixture.create("me_user", Role.USER));
        Cookie token = accessToken(user);

        mockMvc
                .perform(json(patch("/auth/me"), Map.of("phone", "010-2222-3333", "nationality", "VN")).cookie(token))
                .andExpect(status().isOk())
                .andDo(
                        document(
                                "user/update-me",
                                requestFields(
                                        fieldWithPath("name").type(JsonFieldType.STRING).description("이름").optional(),
                                        fieldWithPath("phone").description("휴대폰 번호").optional(),
                                        fieldWithPath("email").type(JsonFieldType.STRING).description("이메일").optional(),
                                        fieldWithPath("nationality").description("국적 (ISO 두 글자 코드, 예: KR)").optional()
                                ),
                                ApiDocumentUtils.commonResult()
                        )
                );

        mockMvc
                .perform(get("/auth/me").cookie(token))
                .andExpect(jsonPath("$.data.name").value("홍길동"))
                .andExpect(jsonPath("$.data.phone").value("010-****-3333"))
                .andExpect(jsonPath("$.data.email").value("te***@example.com"))
                .andExpect(jsonPath("$.data.nationality").value("VN"));
        mockMvc
                .perform(json(patch("/auth/me"), Map.of("name", " ")).cookie(token))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("다른 회원의 휴대폰 번호로는 바꿀 수 없다")
    void updateMeDuplicatedPhone() throws Exception {
        signUp(Map.of()).andExpect(status().isCreated());
        User user = userRepository.save(UserFixture.create("me_user", Role.USER));

        mockMvc
                .perform(json(patch("/auth/me"), Map.of("phone", PHONE)).cookie(accessToken(user)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("비밀번호를 바꾸면 모든 기기에서 로그아웃된다")
    void updatePassword() throws Exception {
        User user = userRepository.save(UserFixture.create("me_user", passwordEncoder.encode("oldPass1!")));
        Cookie token = accessToken(user);
        TokenPair otherDevice = tokenService.issue(user.getId(), user.getRole());
        Map<String, Object> body = Map
                .of("currentPassword", "oldPass1!", "password", "newPass1!", "passwordConfirm", "newPass1!");

        mockMvc
                .perform(
                        json(
                                put("/auth/me/password"),
                                Map
                                        .of(
                                                "currentPassword",
                                                "wrong",
                                                "password",
                                                "newPass1!",
                                                "passwordConfirm",
                                                "newPass1!"
                                        )
                        ).cookie(token)
                )
                .andExpect(status().isBadRequest());
        mockMvc
                .perform(json(put("/auth/me/password"), body).cookie(token))
                .andExpect(status().isOk())
                .andDo(
                        document(
                                "user/update-password",
                                requestFields(
                                        fieldWithPath("currentPassword").description("현재 비밀번호"),
                                        fieldWithPath("password").description("새 비밀번호"),
                                        fieldWithPath("passwordConfirm").description("새 비밀번호 확인")
                                ),
                                ApiDocumentUtils.commonResult()
                        )
                );

        assertThat(passwordEncoder.matches("newPass1!", user.getPassword())).isTrue();
        mockMvc.perform(get("/auth/me").cookie(token)).andExpect(status().isUnauthorized());
        mockMvc
                .perform(
                        get("/auth/me")
                                .cookie(
                                        new Cookie(AuthCookieManager.ACCESS_TOKEN, otherDevice.accessToken().value())
                                )
                )
                .andExpect(status().isUnauthorized());
        assertThatThrownBy(() -> tokenService.reissue(otherDevice.refreshToken().value()))
                .isInstanceOf(InvalidTokenException.class);
    }

    @Test
    @DisplayName("탈퇴하면 개인정보를 지우고, 같은 아이디와 번호로 다시 가입할 수 있다")
    void deleteMe() throws Exception {
        signUp(Map.of()).andExpect(status().isCreated());
        User user = userRepository.findByLoginId(LOGIN_ID).orElseThrow();
        Cookie token = accessToken(user);

        mockMvc
                .perform(json(delete("/auth/me"), Map.of("password", "wrong")).cookie(token))
                .andExpect(status().isBadRequest());
        mockMvc
                .perform(json(delete("/auth/me"), Map.of("password", "password1!")).cookie(token))
                .andExpect(status().isOk())
                .andDo(
                        document(
                                "user/delete-me",
                                requestFields(fieldWithPath("password").description("비밀번호")),
                                ApiDocumentUtils.commonResult()
                        )
                );

        assertThat(user.getStatus()).isEqualTo(UserStatus.WITHDRAWN);
        assertThat(user.getPhone()).isEmpty();
        assertThat(user.getEmail()).isEmpty();
        mockMvc.perform(get("/auth/me").cookie(token)).andExpect(status().isUnauthorized());
        signUp(Map.of()).andExpect(status().isCreated());
    }

    private Cookie accessToken(User user) {
        return new Cookie(
                AuthCookieManager.ACCESS_TOKEN,
                tokenService.issue(user.getId(), user.getRole()).accessToken().value()
        );
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder builder, Map<String, Object> body) {
        return builder.contentType(MediaType.APPLICATION_JSON).content(jsonMapper.writeValueAsString(body));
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
                                "nationality",
                                "UZ",
                                "agreements",
                                List.of("SERVICE", "PRIVACY")
                        )
        );
        body.put("turnstileToken", "token");
        body.putAll(overrides);
        return mockMvc
                .perform(
                        post("/users")
                                .with(request -> {
                                    request.setRemoteAddr(ip);
                                    return request;
                                })
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonMapper.writeValueAsString(body))
                );
    }
}
