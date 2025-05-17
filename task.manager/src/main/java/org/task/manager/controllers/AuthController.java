package org.task.manager.controllers;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.task.manager.dtos.AuthRequest;
import org.task.manager.dtos.AuthResponse;
import org.task.manager.dtos.AuthenticationResponse;
import org.task.manager.dtos.RegisterRequest;
import org.task.manager.config.JwtUtils;
import org.task.manager.entity.User;
import org.task.manager.enums.Role;
import org.task.manager.services.AuthenticationService;
import org.task.manager.services.JwtTokenBlacklistService;
import org.task.manager.services.RefreshTokenService;
import org.task.manager.services.UserService;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtUtils jwtUtils;
    private final AuthenticationService authenticationService;
    private final RefreshTokenService refreshTokenService;
    private final JwtTokenBlacklistService jwtTokenBlacklistService;

    public AuthController(AuthenticationManager authenticationManager, UserService userService, JwtUtils jwtUtils, AuthenticationService authenticationService, RefreshTokenService refreshTokenService, JwtTokenBlacklistService jwtTokenBlacklistService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.jwtUtils = jwtUtils;
        this.authenticationService = authenticationService;
        this.refreshTokenService = refreshTokenService;
        this.jwtTokenBlacklistService = jwtTokenBlacklistService;
    }

    @PostMapping("/public/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {

        try{
            User user = userService.registerUser(request);

            UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                    user.getEmail(), // Ensure this matches what you'll validate later
                    user.getPassword(),
                    user.getAuthorities() // Or real authorities
            );

            String token = jwtUtils.generateToken(userDetails);

            return ResponseEntity.ok(new AuthResponse(token, user.getEmail(), user.getUsername()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }

    }

    @PostMapping("/admin/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest request) {

            try{
                if (!request.getRole().equals(Role.ROLE_ADMIN)) { // Additional check
                    throw new AccessDeniedException("Registered User has no admin role");
                }

                User user = userService.registerUser(request);

                UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                        user.getEmail(),
                        user.getPassword(),
                        user.getAuthorities()
                );

                String token = jwtUtils.generateToken(userDetails);
                return ResponseEntity.ok(new AuthResponse(token, user.getEmail(), user.getUsername()));

            }catch (RuntimeException e)
            {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
            }
    }

//    @PostMapping("/public/login")
//    public ResponseEntity<?> login(@Valid @RequestBody RegisterRequest request){
//
//        try{
//            authenticationManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(
//                            request.getUsername(),
//                            request.getPassword()
//                    )
//            );
//
//            UserDetails userDetails = userService.loadUserByUsername(request.getUsername());
//            String jwtToken = jwtUtils.generateToken(userDetails);
//
//            AuthResponse res = new AuthResponse(jwtToken,request.getEmail(), userDetails.getUsername() );
//
//            return ResponseEntity.ok(res);
//
//        } catch (RuntimeException e) {
//            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
//        }
//    }

    @PostMapping("/public/login")
    public ResponseEntity<?> login(@Valid @RequestBody RegisterRequest request){

        AuthenticationResponse response = authenticationService.authenticate(new AuthRequest(request.getUsername(), request.getPassword()));

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<AuthenticationResponse> refreshToken(@RequestParam Long refreshToken) {
        AuthenticationResponse response = authenticationService.refreshToken(refreshToken);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authHeader) {

        // 2. Blacklist JWT (stateless operation)
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String jwt = authHeader.substring(7);

            String username = jwtUtils.extractUsername(jwt);
            User user = userService.getUser(username);
            Long refreshTokenId = refreshTokenService.getUserIdForRefreshToken(user.getId());
            refreshTokenService.revokeById(refreshTokenId);

            Duration jwtExpiry = jwtUtils.getRemainingValidity(jwt);
            jwtTokenBlacklistService.addToBlacklist(jwt, jwtExpiry);
        }
        return ResponseEntity.noContent().build();
    }
}