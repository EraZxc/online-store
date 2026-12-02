package com.example.onlinestore.controller;
import com.example.onlinestore.model.User;
import com.example.onlinestore.service.UserService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/auth")

public class UserController {
    private final UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }
    @PostMapping("/register")
    public String register(@RequestBody Map<String, String> request ){
        userService.register(
                request.get("username"),
                request.get("password")
        );
        return "Registration successful";
    }
}
