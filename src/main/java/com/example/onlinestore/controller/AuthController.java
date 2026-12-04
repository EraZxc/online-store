package com.example.onlinestore.controller;
import com.example.onlinestore.service.AuthService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import com.example.onlinestore.dto.AuthResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody Map<String, String> request) {

        return authService.login(
                request.get("username"),
                request.get("password")
        );
    }
    @GetMapping("/me")
    public String me(
            @org.springframework.security.core.annotation.AuthenticationPrincipal
            com.example.onlinestore.model.User user
    ){
        return "You are logged in as " + user.getUsername();
    }
    @PostMapping("/refresh")
    public Map<String, String> refresh(
            @RequestBody Map<String, String> request
    ){
        String newAccessToken = authService.refreshAccessToken(
                request.get("refreshToken")
        );
        return Map.of("accessToken", newAccessToken);
    }
    @PostMapping("/logout")
    public String logout(@RequestBody Map<String, String> request){
        authService.logout(request.get("refreshToken"));
        return "Logout successful";
    }
}
