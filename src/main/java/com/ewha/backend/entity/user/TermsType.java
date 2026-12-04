package com.ewha.backend.entity.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 약관 종류. 약관 내용이 바뀌면 version을 올린다.
 */
@Getter
@RequiredArgsConstructor
public enum TermsType {

    SERVICE("1.0", true),
    PRIVACY("1.0", true),
    MARRIAGE_STANDARD("1.0", false);

    private final String  version;
    private final boolean required;
}
