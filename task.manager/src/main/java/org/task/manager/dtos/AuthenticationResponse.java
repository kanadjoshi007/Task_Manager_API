package org.task.manager.dtos;

import jakarta.validation.constraints.NotBlank;

public class AuthenticationResponse {

    @NotBlank
    private Long refreshTokenId;

    @NotBlank
    private String accessToken;

    public AuthenticationResponse(Long refreshTokenId, String accessToken) {
        this.refreshTokenId = refreshTokenId;
        this.accessToken = accessToken;
    }

    public Long getRefreshTokenId() {
        return refreshTokenId;
    }

    public void setRefreshTokenId(Long refreshTokenId) {
        this.refreshTokenId = refreshTokenId;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
}


