package com.ashfaq.Expense_track_api.users.dto;

import java.time.Instant;

import com.ashfaq.Expense_track_api.model.User;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

public class UserRequest {

    // @Data
    // public static class EditUserRequest {
    // private String name;

    // @Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
    // private String phone;

    // private User.Status status;

    // }
    @Data
    public static class EditUserRequest {
        private String name;
        private String phone;
        private User.Status status;
    }

    @Data
    public static class GetAllUsersRequest {
        private String search;
        private Integer pageIndex;
        private Integer pageSize;
        private Instant startDate;
        private Instant endDate;
    }

    @Data
    public static class ForgotPasswordRequest {
        
        @NotBlank(message = "Role is required")
        private User.Role role;

        @NotBlank(message = "Email is required")
        private String email;
    }

    @Data
    public static class ResetPasswordRequest {
        
        @NotBlank(message = "OTP is required")
        private String otp;

        @NotBlank(message = "Password is required")
        private String password;
    }

}
