package org.task.manager.controllers;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestController
public class TokenController {

    @GetMapping("/token")
    public ResponseEntity<Map<String, String>> getToken(HttpServletRequest request) {
        // Get CSRF token from request attributes
        CsrfToken csrfToken = (CsrfToken) request.getAttribute("_csrf");

        if (csrfToken == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("error", "CSRF token not available"));
        }

        // Return both token value and parameter/header names
        Map<String, String> tokenInfo = new HashMap<>();
        tokenInfo.put("token", csrfToken.getToken());
        tokenInfo.put("headerName", csrfToken.getHeaderName());
        tokenInfo.put("parameterName", csrfToken.getParameterName());

        return ResponseEntity.ok(tokenInfo);
    }

}
