package org.task.manager.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.task.manager.entity.RefreshToken;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByIdAndExpiryDateAfter(Long id, Instant expiryDate);
    Optional<RefreshToken> findByToken(String token);
    void deleteByUserId(Long userId);

    @Query("Select r.id from RefreshToken where user_id=:userId")
    Long findByUserId(Long userId);
}
