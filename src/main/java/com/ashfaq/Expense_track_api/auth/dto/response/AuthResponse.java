package com.ashfaq.Expense_track_api.auth.dto.response;

import java.time.Instant;
import java.util.UUID;

import com.ashfaq.Expense_track_api.model.User;

import lombok.AllArgsConstructor;
import lombok.Data;

public class AuthResponse {

    public record UserRegisterResponse(
            UUID id,
            String name,
            String email,
            Instant createdAt,
            Instant updatedAt) {
        public static UserRegisterResponse fromEntity(User user) {
            return new UserRegisterResponse(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getCreatedAt(),
                    user.getUpdatedAt());
        }
    }

    @Data
    @AllArgsConstructor
    public static class UserLoginResponse {
        private UUID id;
        private String name;
        private String email;
        private User.Role role;
        private String accessToken;
        private Instant createdAt;
        private Instant updatedAt;
    }

}
