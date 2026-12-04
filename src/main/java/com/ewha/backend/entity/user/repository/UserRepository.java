package com.ewha.backend.entity.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ewha.backend.entity.user.User;
import com.ewha.backend.entity.user.exception.NotFoundUserException;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByLoginId(String loginId);

    Optional<User> findByPhoneHash(String phoneHash);

    boolean existsByLoginId(String loginId);

    boolean existsByPhoneHash(String phoneHash);

    default User getById(long id) {
        return findById(id).orElseThrow(NotFoundUserException::new);
    }
}
