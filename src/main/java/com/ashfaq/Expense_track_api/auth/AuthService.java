package com.ashfaq.Expense_track_api.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ashfaq.Expense_track_api.auth.dto.AuthRequest;
import com.ashfaq.Expense_track_api.auth.dto.response.AuthResponse;
import com.ashfaq.Expense_track_api.auth.dto.response.AuthResponse.UserLoginResponse;
import com.ashfaq.Expense_track_api.auth.repository.UserRepository;
import com.ashfaq.Expense_track_api.common.ApiResponse;
import com.ashfaq.Expense_track_api.model.User;
import com.ashfaq.Expense_track_api.security.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    @Autowired
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public ApiResponse<AuthResponse.UserRegisterResponse> register(AuthRequest.RegisterRequest req) {

        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            System.out.println("User is Existed");
            throw new IllegalArgumentException("Email already registered");
        }
        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(User.Role.USER);
        user.setStatus(User.Status.ACTIVE);

        User savedUser = userRepository.save(user);

        return new ApiResponse<>(true, "User registered successfully",
                AuthResponse.UserRegisterResponse.fromEntity(savedUser));

    }

    public ApiResponse<AuthResponse.UserLoginResponse> login(AuthRequest.LoginRequest req) {

        User findUser = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(req.getPassword(), findUser.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        String accessToken = jwtUtil.generateToken(findUser.getId(), findUser.getName(), findUser.getEmail());
        findUser.setToken(accessToken);
        userRepository.save(findUser);
        UserLoginResponse response = new UserLoginResponse(
                findUser.getId(),
                findUser.getName(),
                findUser.getEmail(),
                findUser.getRole(),
                accessToken,
                findUser.getCreatedAt(),
                findUser.getUpdatedAt());

        return new ApiResponse<>(true, "Login successful", response);
    }

   
}
