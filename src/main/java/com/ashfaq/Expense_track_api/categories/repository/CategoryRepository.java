package com.ashfaq.Expense_track_api.categories.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ashfaq.Expense_track_api.model.Categories;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface CategoryRepository extends JpaRepository<Categories, UUID>, JpaSpecificationExecutor<Categories> {
    Optional<Categories> findByName(String name); 

}
