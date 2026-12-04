package com.example.onlinestore.service;
import com.example.onlinestore.model.RefreshToken;
import com.example.onlinestore.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;


@Service
public class RefreshTokenService {
    private final RefreshTokenRepository repository;

    public RefreshTokenService(RefreshTokenRepository repository){
        this.repository = repository;
    }
    public void save(String token,
                     String username,
                     long expiration){
        RefreshToken refreshToken = new RefreshToken(
                token,
                username,
                Instant.now().plusMillis(expiration)
        );
       repository.save(refreshToken);
    }
    public RefreshToken validate(String token){

        RefreshToken refreshToken = repository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Refresh token not found")
                );
        if (refreshToken.isRevoked()){
            throw new RuntimeException("Refresh token revoked");
        }
        if (refreshToken.getExpiryDate().isBefore(Instant.now())){
            throw new RuntimeException("Refresh token expired");
        }
        return refreshToken;
    }
    @Transactional
    public void revoke(String token){
        RefreshToken refreshToken = validate(token);
        refreshToken.setRevoked(true);
        repository.save(refreshToken);
    }
}
