package com.ashfaq.Expense_track_api.categories;

// import java.util.Optional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.ashfaq.Expense_track_api.categories.dto.CategoryRequest;
import com.ashfaq.Expense_track_api.categories.dto.response.CategoryResponse;
import com.ashfaq.Expense_track_api.categories.repository.CategoryRepository;
import com.ashfaq.Expense_track_api.common.ApiResponse;
import com.ashfaq.Expense_track_api.model.Categories;
import com.ashfaq.Expense_track_api.users.dto.response.UserResponse;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

    @Autowired
    private final CategoryRepository categoryRepository;

    // ADD Category
    public ApiResponse<CategoryResponse.CategoryCreateResponse> createCategory(
            CategoryRequest.CreateCategoryRequest req) {
        // check if category already exists
        categoryRepository.findByName(req.getName())
                .ifPresent(c -> {
                    throw new IllegalArgumentException("Category already exists with name: " + req.getName());
                });
        // create new category
        Categories category = new Categories();
        category.setName(req.getName());
        category.setUrl(req.getUrl());
        // category.setSubCategories(req.getSubCategories());
        if (req.getSubCategories() != null) {
            List<Categories.SubCategory> subCategories = req.getSubCategories()
                    .stream()
                    .map(subReq -> {
                        Categories.SubCategory sub = new Categories.SubCategory();
                        sub.setName(subReq.getName());
                        sub.setUrl(subReq.getUrl());
                        return sub;
                    })
                    .toList();
            category.setSubCategories(subCategories);
        }
        Categories savedCategory = categoryRepository.save(category);
        CategoryResponse.CategoryCreateResponse response = new CategoryResponse.CategoryCreateResponse(
                savedCategory.getId(),
                savedCategory.getName(),
                savedCategory.getUrl(),
                savedCategory.getSubCategories(),
                savedCategory.getStatus(),
                savedCategory.getCreatedAt(),
                savedCategory.getUpdatedAt());
        return new ApiResponse<>(true, "Category created successfully", response);
    }

    // EDIT Category
    public ApiResponse<CategoryResponse.CategoryUpdateResponse> editCategory(
            UUID id, CategoryRequest.EditCategoryRequest req) {

        Categories findCategories = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        if (req.getName() != null && !req.getName().isBlank()) {
            findCategories.setName(req.getName());
        }

        if (req.getUrl() != null && !req.getUrl().isBlank()) {
            findCategories.setUrl(req.getUrl());
        }

        if (req.getSubCategories() != null) {
            List<Categories.SubCategory> subCategories = req.getSubCategories()
                    .stream()
                    .map(subReq -> {
                        Categories.SubCategory sub = new Categories.SubCategory();
                        sub.setName(subReq.getName());
                        sub.setUrl(subReq.getUrl());
                        return sub;
                    })
                    .toList();
            findCategories.setSubCategories(subCategories);
        }
        Categories updatedCategory = categoryRepository.save(findCategories);
        CategoryResponse.CategoryUpdateResponse response = new CategoryResponse.CategoryUpdateResponse(
                updatedCategory.getId(),
                updatedCategory.getName(),
                updatedCategory.getUrl(),
                updatedCategory.getSubCategories(),
                updatedCategory.getStatus(),
                updatedCategory.getCreatedAt(),
                updatedCategory.getUpdatedAt());
        return new ApiResponse<>(true, "Category updated successfully", response);

    }

    // DELETE Category
    public ApiResponse<Void> deleteCategory(UUID id) {
        Categories findCategories = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        categoryRepository.delete(findCategories);
        return new ApiResponse<>(true, "Category deleted successfully", null);
    }

    // GET ALL Category
    public ApiResponse<CategoryResponse.GetAllCategoryResponse> getAllCategoryResponse(
            CategoryRequest.GetAllCategoryRequest req) {
        int pageIndex = (req.getPageIndex() != null) ? req.getPageIndex() : 0;
        int pageSize = (req.getPageSize() != null) ? req.getPageSize() : 10;

        Pageable pageable = PageRequest.of(pageIndex, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Specification<Categories> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Search filter
            if (req.getSearch() != null && !req.getSearch().isBlank()) {
                String likePattern = "%" + req.getSearch().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("name")), likePattern)));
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
        Page<Categories> categoryPage = categoryRepository.findAll(spec, pageable);

        System.out.println("-----" + categoryPage.getContent());

        if (categoryPage.isEmpty()) {
            return new ApiResponse<>(true, "No users found", new CategoryResponse.GetAllCategoryResponse(
                    List.of(), 0, 0, pageIndex));
        }
        List<CategoryResponse.GetAllCategoryResponse.CategorySummery> categorySummaries = categoryPage.getContent()
                .stream()
                .map(category -> new CategoryResponse.GetAllCategoryResponse.CategorySummery(
                        category.getId(),
                        category.getName(),
                        category.getUrl(),
                        category.getSubCategories(),
                        category.getStatus(),
                        category.getCreatedAt(),
                        category.getUpdatedAt()))
                .toList();
        CategoryResponse.GetAllCategoryResponse response = new CategoryResponse.GetAllCategoryResponse(
                categorySummaries, categoryPage.getTotalElements(), categoryPage.getTotalPages(),
                categoryPage.getNumber());
        return new ApiResponse<>(true, "Categories fetched successfully", response);
    }

}
