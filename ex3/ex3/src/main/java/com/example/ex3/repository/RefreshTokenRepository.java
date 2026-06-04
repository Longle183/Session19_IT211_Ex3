package com.example.ex3.repository;

import com.example.ex3.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    Optional<RefreshToken> findByUserIdAndDeviceId(Long userId, String deviceId);

    @Transactional
    void deleteByUserIdAndDeviceId(Long userId, String deviceId);

    @Transactional
    void deleteByUserId(Long userId);

    @Transactional
    void deleteByExpiryDateBefore(Instant now);
}