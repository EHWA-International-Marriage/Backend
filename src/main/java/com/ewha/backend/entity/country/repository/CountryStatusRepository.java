package com.ewha.backend.entity.country.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ewha.backend.entity._common.Country;
import com.ewha.backend.entity.country.CountryStatus;

public interface CountryStatusRepository extends JpaRepository<CountryStatus, Long> {

    Optional<CountryStatus> findByCountry(Country country);
}
