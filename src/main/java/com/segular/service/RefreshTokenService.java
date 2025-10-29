package com.segular.service;

import com.segular.config.JwtConfig;
import com.segular.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final JwtService jwtService;
    private final JwtConfig jwtConfig;

    // En production, utilisez une base de données plutôt qu'une Map en mémoire
    private final ConcurrentHashMap<String, String> refreshTokenStore = new ConcurrentHashMap<>();

    public void saveRefreshToken(String username, String refreshToken) {
        refreshTokenStore.put(username, refreshToken);
    }

    public boolean validateRefreshToken(String refreshToken) {
        try {
            String username = jwtService.extractUsername(refreshToken);
            String storedToken = refreshTokenStore.get(username);

            return storedToken != null &&
                    storedToken.equals(refreshToken) &&
                    !jwtService.isTokenExpired(refreshToken);
        } catch (Exception e) {
            return false;
        }
    }

    public void deleteRefreshToken(String username) {
        refreshTokenStore.remove(username);
    }

    public String getRefreshToken(String username) {
        return refreshTokenStore.get(username);
    }
}