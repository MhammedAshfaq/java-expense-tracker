package com.ashfaq.Expense_track_api.users.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.ashfaq.Expense_track_api.model.UserVerification;

public interface UserVerificationRepository extends JpaRepository<UserVerification, UUID>, JpaSpecificationExecutor<UserVerification> {
    Optional<UserVerification> findFirstByUserIdAndTypeAndIsUsedFalseOrderByCreatedAtDesc(
            UUID userId, UserVerification.VerificationType type 
    );

    Optional<UserVerification> findFirstByUserIdAndTypeAndOtpAndIsUsedFalseOrderByCreatedAtDesc(
            UUID userId, UserVerification.VerificationType type, String otp
    );
    

    
}
