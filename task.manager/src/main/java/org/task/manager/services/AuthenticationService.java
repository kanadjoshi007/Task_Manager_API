package org.task.manager.services;

import jakarta.transaction.Transactional;
import jakarta.validation.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.task.manager.config.JwtUtils;
import org.task.manager.dtos.AuthRequest;
import org.task.manager.dtos.AuthenticationResponse;
import org.task.manager.entity.RefreshToken;
import org.task.manager.entity.User;
import org.task.manager.repositories.RefreshTokenRepository;
import org.task.manager.repositories.UserRepository;
import java.time.Instant;
import java.time.Period;

@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserService userService;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    public AuthenticationService(AuthenticationManager authenticationManager, JwtUtils jwtUtils, UserService userService, UserRepository userRepository, RefreshTokenRepository refreshTokenRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.userService = userService;
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    public AuthenticationResponse authenticate(final AuthRequest request) {

        // Authenticate the user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword())
        );

        UserDetails userDetails = userService.loadUserByUsername(request.getUsername());

        // Generate JWT access token
        String accessToken = jwtUtils.generateToken(userDetails);

        // Fetch user and create refresh token
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(Instant.now().plus(Period.ofDays(1)));
        refreshTokenRepository.save(refreshToken);

        return new AuthenticationResponse(
                refreshToken.getId(),
                accessToken
        );
    }

    public AuthenticationResponse refreshToken(Long refreshTokenId) {
        final var refreshTokenEntity = refreshTokenRepository
                .findByIdAndExpiryDateAfter(refreshTokenId, Instant.now())
                .orElseThrow(() -> new ValidationException("Invalid or expired refresh token"));

        UserDetails userDetails = userService.loadUserByUsername(refreshTokenEntity.getUser().getUsername());

        final var newAccessToken = jwtUtils
                .generateToken(userDetails);
        return new AuthenticationResponse(refreshTokenId,newAccessToken);
    }

    @Transactional
    public void revokeRefreshToken(Long refreshToken) {
        refreshTokenRepository.deleteById(refreshToken);
    }
}
