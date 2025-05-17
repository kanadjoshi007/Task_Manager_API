package org.task.manager.services;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.passay.PasswordData;
import org.passay.PasswordValidator;
import org.passay.RuleResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.task.manager.config.PasswordPolicyConfig;
import org.task.manager.entity.PasswordResetToken;
import org.task.manager.entity.User;
import org.task.manager.repositories.PasswordResetTokenRepository;
import org.task.manager.repositories.UserRepository;

import java.time.Instant;
import java.util.UUID;
import java.util.stream.Collectors;

public class PasswordService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final PasswordPolicyConfig passwordPolicyConfig;

    public PasswordService(UserRepository userRepository, PasswordResetTokenRepository tokenRepository, PasswordEncoder passwordEncoder, EmailService emailService, PasswordPolicyConfig passwordPolicyConfig) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.passwordPolicyConfig = passwordPolicyConfig;
    }

    @Transactional
    public void initiatePasswordReset(String email){

        User user = userRepository.findByEmail(email).orElseThrow(()->new EntityNotFoundException("User not found"));
        String token = UUID.randomUUID().toString();
        PasswordResetToken passwordResetToken = new PasswordResetToken(token,user);
        tokenRepository.save(passwordResetToken);

        emailService.sendPasswordResetEmail(
                user.getEmail(), token
        );
    }

    @Transactional
    public void changePassword(User user, String newPassword) {
        PasswordValidator validator = passwordPolicyConfig.passwordValidator();
        RuleResult result = validator.validate(new PasswordData(newPassword));

        if (!result.isValid()) {
            throw new IllegalArgumentException(
                    validator.getMessages(result).stream()
                            .collect(Collectors.joining(", "))
            );
        }

        user.setPassword(passwordEncoder.encode(newPassword));
    }

    @Transactional
    public void completePasswordReset(String token, String newPassword){

        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new SecurityException("Invalid token"));

        if (resetToken.getExpiryDate().isBefore(Instant.now())) {
            throw new SecurityException("Token expired");
        }

        User user = resetToken.getUser();
        changePassword(user, newPassword);
        tokenRepository.delete(resetToken);

    }

}
