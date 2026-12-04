package com.ewha.backend.entity.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ewha.backend.entity.user.TermsAgreement;

public interface TermsAgreementRepository extends JpaRepository<TermsAgreement, Long> {
}
