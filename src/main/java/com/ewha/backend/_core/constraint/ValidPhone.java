package com.ewha.backend._core.constraint;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.Pattern;

/**
 * 한국 휴대폰 번호(010-1234-5678) 또는 국가 번호를 붙인 해외 번호(+84912345678). null은 통과한다.
 */
@Documented
@Pattern(regexp = "^(01[016789]-?\\d{3,4}-?\\d{4}|\\+(?!82)[1-9]\\d{6,14})$")
@ReportAsSingleViolation
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPhone {

    String message() default "휴대폰 번호 형식이 올바르지 않습니다.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
