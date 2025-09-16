package com.ashfaq.Expense_track_api.categories;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ashfaq.Expense_track_api.categories.dto.CategoryRequest;
import com.ashfaq.Expense_track_api.categories.dto.response.CategoryResponse;
import com.ashfaq.Expense_track_api.common.ApiResponse;

import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    public final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Add Category
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<CategoryResponse.CategoryCreateResponse>> createCategory(
            @RequestBody CategoryRequest.CreateCategoryRequest req) {
        return ResponseEntity.ok(categoryService.createCategory(req));
    }

    // Edit Category
    @PatchMapping("/edit/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse.CategoryUpdateResponse>> editCategory(@PathVariable UUID id,
            @RequestBody CategoryRequest.EditCategoryRequest req) {
        return ResponseEntity.ok(categoryService.editCategory(id, req));
    }

    // Delete Category
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse> deleteCategory(@PathVariable UUID id) {
        return ResponseEntity.ok(categoryService.deleteCategory(id));
    }

    // Get All Category
    @PostMapping("/list")
    public ResponseEntity<ApiResponse<CategoryResponse.GetAllCategoryResponse>> getAllCategoryResponse(
            @RequestBody CategoryRequest.GetAllCategoryRequest req) {
        return ResponseEntity.ok(categoryService.getAllCategoryResponse(req));
    }

}
