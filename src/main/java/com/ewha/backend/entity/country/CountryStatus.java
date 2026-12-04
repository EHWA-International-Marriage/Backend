package com.ewha.backend.entity.country;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.ewha.backend.entity._common.BaseTimeEntity;
import com.ewha.backend.entity._common.Country;

/**
 * 국가별 상담 가능 상태. 저장된 적이 없는 국가는 상담 가능으로 본다.
 */
@Entity
@Getter
@Table(name = "country_statuses")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CountryStatus extends BaseTimeEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 20, columnDefinition = "varchar(20)")
    private Country country;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, columnDefinition = "varchar(20)")
    private ConsultAvailability status;

    private CountryStatus(Country country, ConsultAvailability status) {
        this.country = country;
        this.status = status;
    }

    public static CountryStatus of(Country country, ConsultAvailability status) {
        return new CountryStatus(country, status);
    }

    public void changeStatus(ConsultAvailability status) {
        this.status = status;
    }
}
