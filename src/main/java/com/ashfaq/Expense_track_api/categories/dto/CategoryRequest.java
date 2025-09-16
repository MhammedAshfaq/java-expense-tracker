package com.ashfaq.Expense_track_api.categories.dto;

import java.time.Instant;
import java.util.List;

import com.ashfaq.Expense_track_api.model.Categories;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class CategoryRequest {

    @Data
    public static class CreateCategoryRequest {
        @NotBlank(message = "Name is required")
        private String name;

        @NotBlank(message = "URL is required")
        private String url;

        private List<CategoryRequest.SubCategory> subCategories;
    }

    @Data
    public static class EditCategoryRequest {
        private String name;
        private String url;
        private List<CategoryRequest.SubCategory> subCategories;
    }

    @Data
    public static class GetAllCategoryRequest {
        private String search;
        private Integer pageIndex;
        private Integer pageSize;
        private Instant startDate;
        private Instant endDate;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SubCategory {
        private String name;
        private String url;
    }

}
