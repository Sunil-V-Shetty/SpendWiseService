package com.sunilshetty.spendwise.auth;

public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {
}
