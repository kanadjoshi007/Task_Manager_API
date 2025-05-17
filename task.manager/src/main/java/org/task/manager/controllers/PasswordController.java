package org.task.manager.controllers;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.task.manager.entity.User;
import org.task.manager.repositories.UserRepository;
import org.task.manager.services.AuthenticationService;
import org.task.manager.services.PasswordService;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth/password")
public class PasswordController {

    private final PasswordService passwordService;
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;

    public PasswordController(PasswordService passwordService, AuthenticationManager authenticationManager, UserRepository userRepository) {
        this.passwordService = passwordService;
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
    }

    @PostMapping("/forgot")
    public ResponseEntity<?> forgotPassword(@RequestParam String email) {
        passwordService.initiatePasswordReset(email);
        return ResponseEntity.ok("Password reset link sent");
    }

    @PostMapping("/reset")
    public ResponseEntity<?> resetPassword(
            @RequestParam String token,
            @RequestParam String newPassword) {

        passwordService.completePasswordReset(token, newPassword);
        return ResponseEntity.ok("Password updated successfully");
    }

    @PostMapping("/change")
    public ResponseEntity<?> changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            Principal principal) {

        // Verify current password
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        principal.getName(),
                        currentPassword
                )
        );

        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        passwordService.changePassword(user, newPassword);
        return ResponseEntity.ok("Password changed successfully");
    }
}