package com.ewha.backend.api.consult.service;

import java.time.Clock;
import java.time.Duration;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ewha.backend._core.infrastructure.client.TurnstileClient;
import com.ewha.backend._core.infrastructure.redis.RateLimiter;
import com.ewha.backend.api.auth.dto.JwtAuthentication;
import com.ewha.backend.api.consult.dto.request.PostConsultReq;
import com.ewha.backend.api.consult.dto.response.GetConsultStatusRes;
import com.ewha.backend.api.consult.dto.response.GetMyConsultRes;
import com.ewha.backend.entity.consult.Consult;
import com.ewha.backend.entity.consult.repository.ConsultQueryRepository;
import com.ewha.backend.entity.consult.repository.ConsultRepository;
import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConsultService {

    private static final int      MAX_CONSULTS   = 5;
    private static final Duration CONSULT_WINDOW = Duration.ofHours(1);

    private final ConsultRepository      consultRepository;
    private final ConsultQueryRepository consultQueryRepository;
    private final UserRepository         userRepository;
    private final TurnstileClient        turnstileClient;
    private final RateLimiter            rateLimiter;
    private final Clock                  clock;

    @Transactional
    public long createConsult(PostConsultReq req, String ip) {
        rateLimiter.acquire("consult:" + ip, MAX_CONSULTS, CONSULT_WINDOW);
        turnstileClient.verify(req.turnstileToken());

        User user = JwtAuthentication.findUserId().map(userRepository::getReferenceById).orElse(null);
        Consult consult = Consult
                .of(
                        user,
                        req.name(),
                        req.phone().replace("-", ""),
                        req.country(),
                        req.content(),
                        clock.instant()
                );
        return consultRepository.save(consult).getId();
    }

    public Page<GetConsultStatusRes> getConsultStatuses(Pageable pageable) {
        return consultQueryRepository.search(null, null, null, pageable).map(GetConsultStatusRes::from);
    }

    public Page<GetMyConsultRes> getMyConsults(Pageable pageable) {
        return consultQueryRepository
                .search(JwtAuthentication.getUserId(), null, null, pageable)
                .map(GetMyConsultRes::from);
    }

    public GetMyConsultRes getMyConsult(long id) {
        return GetMyConsultRes.from(consultRepository.getByIdAndUserId(id, JwtAuthentication.getUserId()));
    }
}
