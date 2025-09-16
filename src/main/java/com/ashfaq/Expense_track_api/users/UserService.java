package com.ashfaq.Expense_track_api.users;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ashfaq.Expense_track_api.auth.repository.UserRepository;
import com.ashfaq.Expense_track_api.common.ApiResponse;
import com.ashfaq.Expense_track_api.model.User;
import com.ashfaq.Expense_track_api.model.UserVerification;
import com.ashfaq.Expense_track_api.users.dto.UserRequest;
import com.ashfaq.Expense_track_api.users.dto.response.UserResponse;
import com.ashfaq.Expense_track_api.users.repository.UserVerificationRepository;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    @Autowired
    private final UserRepository userRepository;
    private final UserVerificationRepository userVerificationRepository;
    private final PasswordEncoder passwordEncoder;

    public ApiResponse<UserResponse.UserEditResponse> editUser(UUID id, UserRequest.EditUserRequest req) {
        User findUser = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (req.getName() != null && !req.getName().isBlank()) {
            findUser.setName(req.getName());
        }

        if (req.getPhone() != null && !req.getPhone().isBlank()) {
            findUser.setPhone(req.getPhone());
        }

        if (req.getStatus() != null) {
            findUser.setStatus(req.getStatus());
        }
        User updatedUser = userRepository.save(findUser);

        UserResponse.UserEditResponse response = new UserResponse.UserEditResponse(
                updatedUser.getId(),
                updatedUser.getName(),
                updatedUser.getEmail(),
                updatedUser.getPhone(),
                updatedUser.getRole(),
                updatedUser.getStatus(),
                updatedUser.getCreatedAt(),
                updatedUser.getUpdatedAt());
        return new ApiResponse<>(true, "User updated successfully", response);
    }

    // DELETE USER
    public ApiResponse<Void> deleteUser(UUID id) {
        User findUer = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        userRepository.delete(findUer);
        return new ApiResponse<>(true, "User deleted successfully", null);
    }

    // GET USER BY ID
    public ApiResponse<UserResponse.GetUserByIdResponse> getUserById(UUID id) {
        User findUser = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        UserResponse.GetUserByIdResponse response = new UserResponse.GetUserByIdResponse(findUser.getId(),
                findUser.getName(),
                findUser.getEmail(),
                findUser.getPhone(),
                findUser.getRole(),
                findUser.getStatus(),
                findUser.getCreatedAt(),
                findUser.getUpdatedAt());
        return new ApiResponse<>(true, "User data fetched successfully", response);
    }

    // GET ALL USERS
    public ApiResponse<UserResponse.GetAllUsersResponse> getAllUsers(UserRequest.GetAllUsersRequest req) {
        int pageIndex = (req.getPageIndex() != null)
                ? req.getPageIndex()
                : 0;
        int pageSize = (req.getPageSize() != null) ? req.getPageSize() : 10;

        Pageable pageable = PageRequest.of(pageIndex, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Specification<User> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Search filter
            if (req.getSearch() != null && !req.getSearch().isBlank()) {
                String likePattern = "%" + req.getSearch().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), likePattern),
                        cb.like(cb.lower(root.get("email")), likePattern),
                        cb.like(cb.lower(root.get("phone")), likePattern)));
            }

            // Date range filter
            if (req.getStartDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), req.getStartDate()));
            }
            if (req.getEndDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), req.getEndDate()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<User> usersPage = userRepository.findAll(spec, pageable);
        System.out.println("-----" + usersPage.getContent());

        if (usersPage.isEmpty()) {
            return new ApiResponse<>(true, "No users found", new UserResponse.GetAllUsersResponse(
                    List.of(), 0, 0, pageIndex));
        }

        List<UserResponse.GetAllUsersResponse.UserSummary> userSummaries = usersPage.getContent().stream()
                .map(user -> new UserResponse.GetAllUsersResponse.UserSummary(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getPhone(),
                        user.getStatus(),
                        user.getRole(),
                        user.getCreatedAt(),
                        user.getUpdatedAt()))
                .toList();

        UserResponse.GetAllUsersResponse response = new UserResponse.GetAllUsersResponse(
                userSummaries,
                usersPage.getTotalElements(),
                usersPage.getTotalPages(),
                usersPage.getNumber());

        return new ApiResponse<>(true, "Users fetched successfully", response);

    }

    // FORGOT PASSWORD
    public ApiResponse<UserResponse.ForgotPasswordResponse> forgotPassword(UserRequest.ForgotPasswordRequest req) {
        User findUser = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email"));

        Optional<UserVerification> findUserVerification = userVerificationRepository
                .findFirstByUserIdAndTypeAndIsUsedFalseOrderByCreatedAtDesc(findUser.getId(),
                        UserVerification.VerificationType.FORGOT_PASSWORD);

        UserVerification otpEntity;
        Instant now = Instant.now();

        if (findUserVerification.isPresent()) {
            UserVerification existingOtp = findUserVerification.get();

            if (existingOtp.getExpiryTime().isAfter(now)) {
                // ✅ OTP is still valid → return same one
                otpEntity = existingOtp;
            } else {
                // ❌ Expired → mark old OTP as used, create new one
                existingOtp.setIsUsed(true);
                userVerificationRepository.save(existingOtp);

                otpEntity = createOtp(findUser, UserVerification.VerificationType.FORGOT_PASSWORD);
            }
        } else {
            // No OTP → create new one
            otpEntity = createOtp(findUser, UserVerification.VerificationType.FORGOT_PASSWORD);
        }

        UserResponse.ForgotPasswordResponse response = new UserResponse.ForgotPasswordResponse(
                findUser.getId(), otpEntity.getOtp(), otpEntity.getType(), otpEntity.getCreatedAt(),
                otpEntity.getExpiryTime());

        return new ApiResponse<>(true, "OTP sent successfully - (currently email service is disable)", response);
    }

    // RESET PASSWORD
    public ApiResponse<Void> resetPassword(UUID id, UserRequest.ResetPasswordRequest req) {
        // find the user
        User findUer = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // find the user-verification
        UserVerification userVerification = userVerificationRepository.findFirstByUserIdAndTypeAndOtpAndIsUsedFalseOrderByCreatedAtDesc(
                id,
                UserVerification.VerificationType.FORGOT_PASSWORD,
                req.getOtp()).orElseThrow(() -> new IllegalArgumentException("Invalid or expired OTP"));

        // 3. Check if OTP already used
        if (Boolean.TRUE.equals(userVerification.getIsUsed())) {
            throw new IllegalArgumentException("OTP already used");
        }

        // 4. Check OTP expiry
        if (userVerification.getExpiryTime().isBefore(Instant.now())) {
            throw new IllegalArgumentException("OTP has expired");
        }

        // 5. Encode and update password
        String hashedPassword = passwordEncoder.encode(req.getPassword());
        findUer.setPassword(hashedPassword);
        userRepository.save(findUer);

        // 6. Mark OTP as used
        userVerification.setIsUsed(true);
        userVerificationRepository.save(userVerification);

        // 7. Return response
        return new ApiResponse<>(true, "Password reset successfully", null);
    }

    // Helper method for create user verification
    private UserVerification createOtp(User user, UserVerification.VerificationType type) {
        String otp = String.valueOf((int) (Math.random() * 900000) + 100000); // 6-digit random
        Instant expiry = Instant.now().plusSeconds(300); // 5 min validity

        UserVerification entity = new UserVerification();
        entity.setUser(user);
        entity.setOtp(otp);
        entity.setType(type);
        entity.setIsUsed(false);
        entity.setExpiryTime(expiry);

        return userVerificationRepository.save(entity);
    }

}
