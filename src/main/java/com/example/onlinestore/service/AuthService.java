package com.example.onlinestore.service;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import tools.jackson.databind.node.StringNode;
@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authencticationManager,
            JwtService jwtService
    ){
        this.authenticationManager = authencticationManager;
        this.jwtService = jwtService;
    }
    public String login(String username, String password){
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        username,
                        password
                )
        );
        return jwtService.generateToken(username);
    }
}
