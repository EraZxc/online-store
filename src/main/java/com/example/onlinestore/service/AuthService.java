package com.example.onlinestore.service;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import tools.jackson.databind.node.StringNode;
import com.example.onlinestore.dto.AuthResponse;
import org.springframework.beans.factory.annotation.Value;
import com.example.onlinestore.model.RefreshToken;
import org.slf4j.Logger;
import org.springframework.security.authentication.BadCredentialsException;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final long refreshExpiration;
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            @Value("${jwt.refresh-expiration}") long refreshExpiration
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.refreshExpiration = refreshExpiration;
    }

    public AuthResponse login(String username, String password) {

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            username,
                            password
                    )
            );

            log.info("User successfully authenticated: {}", username);

            String accessToken = jwtService.generateAccessToken(username);
            String refreshToken = jwtService.generateRefreshToken(username);

            refreshTokenService.save(
                    refreshToken,
                    username,
                    refreshExpiration
            );

            return new AuthResponse(accessToken, refreshToken);

        } catch (BadCredentialsException e) {

            log.warn("Failed login attempt for username: {}", username);

            throw e;
        }
    }

    public String refreshAccessToken(String refreshToken) {
        RefreshToken storedToken = refreshTokenService.validate(refreshToken);
        String username = storedToken.getUsername();
        return jwtService.generateAccessToken(username);
    }
    public void logout(String refreshToken){
        refreshTokenService.revoke(refreshToken);
    }
}
