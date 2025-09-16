package com.ashfaq.Expense_track_api.users;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ashfaq.Expense_track_api.common.ApiResponse;
import com.ashfaq.Expense_track_api.users.dto.UserRequest;
import com.ashfaq.Expense_track_api.users.dto.response.UserResponse;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Edit User
    @PutMapping("/edit/{id}")
    public ResponseEntity<ApiResponse<UserResponse.UserEditResponse>> editUser(
            @PathVariable UUID id,
            @RequestBody UserRequest.EditUserRequest req) {
        return ResponseEntity.ok(userService.editUser(id, req));
    }

    // Delete User
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.deleteUser(id));
    }

    // Get User by id
    @GetMapping("/get-by/{id}")
    public ResponseEntity<ApiResponse<UserResponse.GetUserByIdResponse>> getUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    // Get all users
    @PostMapping("/list")
    public ResponseEntity<ApiResponse<UserResponse.GetAllUsersResponse>> getAllUsers(
            @RequestBody UserRequest.GetAllUsersRequest req) {
        return ResponseEntity.ok(userService.getAllUsers(req));
    }

    // Forgot password
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<UserResponse.ForgotPasswordResponse>> forgotPassword(
            @RequestBody UserRequest.ForgotPasswordRequest req) {
                System.out.println("&&&&&&&&&" + req);
        return ResponseEntity.ok(userService.forgotPassword(req));
    }

    // Reset Password
    @PostMapping("/reset-password/{id}")
    public ResponseEntity<ApiResponse> resetPassword(@PathVariable UUID id,
            @RequestBody UserRequest.ResetPasswordRequest req) {
        return ResponseEntity.ok(userService.resetPassword(id, req));
    }

}
