package com.example.onlinestore.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.function.LongFunction;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 1000)
    private String token;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private Instant expiryDate;

    @Column(nullable = false)
    private boolean revoked = false;

    public RefreshToken(){

    }
    public RefreshToken(
        String token,
        String username,
        Instant expiryDate){

        this.token = token;
        this.username = username;
        this.expiryDate = expiryDate;
        this.revoked = false;
    }
    public Long getId(){
        return id;
    }
    public String getToken(){
        return token;
    }
    public Instant getExpiryDate(){
        return expiryDate;
    }
    public String getUsername(){
        return username;
    }
    public boolean isRevoked(){
        return revoked;
    }
    public void setRevoked(boolean revoked){
        this.revoked = revoked;
    }


}
