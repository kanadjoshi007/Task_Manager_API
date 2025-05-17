package org.task.manager.services;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.task.manager.config.JwtUtils;
import org.task.manager.entity.RefreshToken;
import org.task.manager.repositories.RefreshTokenRepository;
import org.task.manager.repositories.UserRepository;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, UserRepository userRepository, JwtUtils jwtUtils) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.jwtUtils = jwtUtils;
    }

    // Duration for refresh token validity (e.g., 7 days)
    private final Duration refreshTokenDuration = Duration.ofDays(7);

    @Transactional
    public RefreshToken createRefreshToken(Long userId) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(userRepository.findById(userId).orElseThrow(
                () -> new EntityNotFoundException("User not found"))
        );
        refreshToken.setExpiryDate(Instant.now().plus(refreshTokenDuration));
        refreshToken.setToken(UUID.randomUUID().toString());
        return refreshTokenRepository.save(refreshToken);
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token)
                .filter(this::verifyExpiration);
    }

    @Transactional
    public void revokeById(Long id) {
        refreshTokenRepository.deleteById(id);
    }

    @Transactional
    public void revokeAllForUser(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }

    public Long getUserIdForRefreshToken(Long userId){

        return refreshTokenRepository.findByUserId(userId);
    }

    @Transactional
    private boolean verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            return false;
        }
        return true;
    }
}
