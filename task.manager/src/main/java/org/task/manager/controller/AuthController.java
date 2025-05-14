package org.task.manager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.task.manager.auth.AuthResponse;
import org.task.manager.auth.RegisterRequest;
import org.task.manager.config.JwtUtils;
import org.task.manager.entity.User;
import org.task.manager.service.UserService;
import org.springframework.util.StringUtils;


import java.util.Collections;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtUtils jwtUtils;

    public AuthController(AuthenticationManager authenticationManager, UserService userService, JwtUtils jwtUtils) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/public/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        // 1. Register user
        User user = userService.registerUser(request);

        // 2. Load user details PROPERLY
        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(), // Ensure this matches what you'll validate later
                user.getPassword(),
                Collections.emptyList() // Or real authorities
        );

        // 3. Generate token
        String token = jwtUtils.generateToken(userDetails);

        return ResponseEntity.ok(new AuthResponse(token, user.getEmail(), user.getUsername()));
    }

    @PostMapping("/admin/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest request) {
        if (!request.getRole().equals("ADMIN")) { // Additional check
            throw new AccessDeniedException("Only admins can create accounts");
        }

        User user = userService.registerUser(request);

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getEmail(), // Ensure this matches what you'll validate later
                user.getPassword(),
                Collections.emptyList() //  authorities
        );

        String token = jwtUtils.generateToken(userDetails);
        return ResponseEntity.ok(new AuthResponse(token, user.getEmail(), user.getUsername()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody RegisterRequest request){

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        UserDetails userDetails = userService.loadUserByUsername(request.getEmail());
        String jwtToken = jwtUtils.generateToken(userDetails);

        AuthResponse res = new AuthResponse(jwtToken,request.getEmail(), userDetails.getUsername() );

        return ResponseEntity.ok(res);
    }

}
