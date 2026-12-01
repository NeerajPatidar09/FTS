package com.lost.fts.security.token;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenCookieService {

    @Value("${app.jwt.refreshCookieName}")
    private String cookieName;

    @Value("${app.jwt.refreshCookieSecure:true}")
    private boolean secure;

    @Value("${aapp.jwt.refreshCookieSameSite:Strict}")
    private String sameSite;

    @Value("${app.jwt.refreshTokenExpiration}")
    private long refreshExpiration;

    public ResponseCookie createCookie(String token) {

        return ResponseCookie.from(cookieName, token)
                .httpOnly(true)
                .secure(secure)
                .path("/api/v1/auth")
                .maxAge(refreshExpiration / 1000)
                .sameSite(sameSite)
                .build();
    }

    public ResponseCookie clearCookie() {

        return ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(secure)
                .path("/api/v1/auth")
                .maxAge(0)
                .sameSite(sameSite)
                .build();
    }
}