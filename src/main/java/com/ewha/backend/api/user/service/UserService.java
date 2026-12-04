package com.ewha.backend.api.user.service;

import java.time.Clock;
import java.time.Instant;
import java.util.Arrays;
import java.util.Set;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ewha.backend._core.exception.BadRequestException;
import com.ewha.backend._core.exception.DuplicateException;
import com.ewha.backend._core.infrastructure.converter.PhoneHasher;
import com.ewha.backend.api.auth.dto.JwtAuthentication;
import com.ewha.backend.api.user.dto.request.PostUserReq;
import com.ewha.backend.api.user.dto.response.GetMeRes;
import com.ewha.backend.api.user.dto.response.LoginIdAvailabilityRes;
import com.ewha.backend.entity.user.TermsAgreement;
import com.ewha.backend.entity.user.TermsType;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.repository.TermsAgreementRepository;
import com.ewha.backend.entity.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository           userRepository;
    private final TermsAgreementRepository termsAgreementRepository;
    private final PasswordEncoder          passwordEncoder;
    private final PhoneHasher              phoneHasher;
    private final Clock                    clock;

    @Transactional
    public long createUser(PostUserReq req) {
        if (!req.password().equals(req.passwordConfirm())) {
            throw new BadRequestException("비밀번호와 비밀번호 확인이 다릅니다.");
        }
        validateRequiredTerms(req.agreements());

        String phone = req.phone().replace("-", "");
        String phoneHash = phoneHasher.hash(phone);
        if (userRepository.existsByLoginId(req.loginId())) {
            throw new DuplicateException("아이디");
        }
        if (userRepository.existsByPhoneHash(phoneHash)) {
            throw new DuplicateException("휴대폰 번호");
        }

        User user = save(
                User
                        .of(
                                req.loginId(),
                                passwordEncoder.encode(req.password()),
                                req.name(),
                                phone,
                                phoneHash,
                                req.email(),
                                req.country()
                        )
        );
        Instant now = clock.instant();
        termsAgreementRepository
                .saveAll(
                        Arrays
                                .stream(TermsType.values())
                                .map(type -> TermsAgreement.of(user, type, req.agreements().contains(type), now))
                                .toList()
                );
        return user.getId();
    }

    public LoginIdAvailabilityRes getLoginIdAvailability(String loginId) {
        return new LoginIdAvailabilityRes(!userRepository.existsByLoginId(loginId));
    }

    public GetMeRes getMe() {
        return GetMeRes.from(userRepository.getById(JwtAuthentication.getUserId()));
    }

    // 같은 아이디·번호로 동시에 가입하면 중복 확인을 통과할 수 있어 DB unique 제약으로 한 번 더 막는다
    private User save(User user) {
        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateException("아이디 또는 휴대폰 번호");
        }
    }

    private static void validateRequiredTerms(Set<TermsType> agreements) {
        boolean missing = Arrays
                .stream(TermsType.values())
                .anyMatch(type -> type.isRequired() && !agreements.contains(type));
        if (missing) {
            throw new BadRequestException("필수 약관에 동의해주세요.");
        }
    }
}
