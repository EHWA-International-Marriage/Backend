package com.ewha.backend.entity.consult.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ewha.backend.entity.consult.Consult;
import com.ewha.backend.entity.consult.exception.NotFoundConsultException;

public interface ConsultRepository extends JpaRepository<Consult, Long> {

    Optional<Consult> findByIdAndUserId(long id, long userId);

    default Consult getById(long id) {
        return findById(id).orElseThrow(NotFoundConsultException::new);
    }

    default Consult getByIdAndUserId(long id, long userId) {
        return findByIdAndUserId(id, userId).orElseThrow(NotFoundConsultException::new);
    }
}
