package com.ashfaq.Expense_track_api.auth.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.ashfaq.Expense_track_api.model.User;


public interface UserRepository extends JpaRepository<User, UUID>, JpaSpecificationExecutor<User>{
    Optional<User> findByEmail(String email);
}