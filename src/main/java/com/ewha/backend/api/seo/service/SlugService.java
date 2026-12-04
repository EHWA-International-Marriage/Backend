package com.ewha.backend.api.seo.service;

import java.text.Normalizer;
import java.util.Set;
import java.util.regex.Pattern;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ewha.backend._core.exception.BadRequestException;
import com.ewha.backend.entity.seo.SlugHistory;
import com.ewha.backend.entity.seo.SlugTarget;
import com.ewha.backend.entity.seo.repository.SlugHistoryRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SlugService {

    private static final int         MAX_LENGTH = 100;
    private static final Pattern     PATTERN    = Pattern.compile("[a-z0-9가-힣]+(-[a-z0-9가-힣]+)*");
    private static final Set<String> RESERVED   = Set.of("admin", "api", "auth", "login", "signup", "index");

    private final SlugHistoryRepository slugHistoryRepository;

    /**
     * 한글 자모를 합친 뒤(NFC) 형식을 검사한다.
     */
    public String normalize(String slug) {
        String normalized = Normalizer.normalize(slug, Normalizer.Form.NFC);
        if (normalized.length() > MAX_LENGTH || !PATTERN.matcher(normalized).matches() || RESERVED
                .contains(normalized)) {
            throw new BadRequestException("주소는 영문 소문자, 숫자, 한글과 -만 사용해 100자 이하로 입력해주세요.");
        }
        return normalized;
    }

    /**
     * 이전 slug를 남겨 새 주소로 연결한다. 새로 쓰는 slug는 이전 주소 목록에서 뺀다.
     */
    @Transactional
    public void change(SlugTarget targetType, long targetId, String oldSlug, String newSlug) {
        if (newSlug != null) {
            slugHistoryRepository.deleteBySlug(targetType, newSlug);
        }
        if (oldSlug != null && !oldSlug.equals(newSlug)) {
            slugHistoryRepository.deleteBySlug(targetType, oldSlug);
            slugHistoryRepository.save(SlugHistory.of(targetType, targetId, oldSlug));
        }
    }

    @Transactional
    public void deleteAll(SlugTarget targetType, long targetId) {
        slugHistoryRepository.deleteByTarget(targetType, targetId);
    }
}
