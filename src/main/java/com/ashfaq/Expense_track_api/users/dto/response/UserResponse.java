package com.ashfaq.Expense_track_api.users.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.ashfaq.Expense_track_api.model.User;
import com.ashfaq.Expense_track_api.model.UserVerification;

import lombok.AllArgsConstructor;
import lombok.Data;

public class UserResponse {

    @Data
    @AllArgsConstructor
    public static class UserEditResponse {
        private UUID id;
        private String name;
        private String email;
        private String phone;
        private User.Role role;
        private User.Status status;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    @AllArgsConstructor
    public static class GetUserByIdResponse {
        private UUID id;
        private String name;
        private String email;
        private String phone;
        private User.Role role;
        private User.Status status;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    @AllArgsConstructor
    public static class GetAllUsersResponse {
        private List<UserSummary> users;
        private long totalElements;
        private int totalPages;
        private int currentPage;

        @Data
        @AllArgsConstructor
        public static class UserSummary {
            private UUID id;
            private String name;
            private String email;
            private String phone;
            private User.Status status;
            private User.Role role;
            private Instant createdAt;
            private Instant updatedAt;
        }
    }

    @Data
    @AllArgsConstructor
    public static class ForgotPasswordResponse {
        private UUID userId;
        private String OTP;
        private UserVerification.VerificationType type;
        private Instant createdAt;
        private Instant expiryAt;
    }

}
