package com.neerumarga.neerumarga_api.repository;

import com.neerumarga.neerumarga_api.entity.PasswordResetToken;
import com.neerumarga.neerumarga_api.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    Optional<PasswordResetToken> findByUser(User user);

    void deleteByUser(User user);
}