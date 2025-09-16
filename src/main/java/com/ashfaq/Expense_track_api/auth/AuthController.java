package com.ashfaq.Expense_track_api.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ashfaq.Expense_track_api.auth.dto.AuthRequest;
import com.ashfaq.Expense_track_api.auth.dto.response.AuthResponse;
import com.ashfaq.Expense_track_api.common.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse.UserRegisterResponse>> register(@Valid @RequestBody AuthRequest.RegisterRequest req) {
        return ResponseEntity.ok(authService.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse.UserLoginResponse>> login(@RequestBody AuthRequest.LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    

    
}
