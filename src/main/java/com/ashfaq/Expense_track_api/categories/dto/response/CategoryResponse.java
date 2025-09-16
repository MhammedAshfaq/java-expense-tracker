package com.ashfaq.Expense_track_api.categories.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.ashfaq.Expense_track_api.model.Categories;

import lombok.AllArgsConstructor;
import lombok.Data;

public class CategoryResponse {

    @Data
    @AllArgsConstructor
    public static class CategoryCreateResponse {
        private UUID id;
        private String name;
        private String url;
        private List<Categories.SubCategory> subCategories;
        private Categories.Status status;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    @AllArgsConstructor
    public static class CategoryUpdateResponse {
        private UUID id;
        private String name;
        private String url;
        private List<Categories.SubCategory> subCategories;
        private Categories.Status status;
        private Instant createdAt;
        private Instant updatedAt;
    }

    @Data
    @AllArgsConstructor
    public static class GetAllCategoryResponse {
        private List<CategorySummery> categories;
        private long totalElements;
        private int totalPages;
        private int currentPage;

        @Data
        @AllArgsConstructor
        public static class CategorySummery {
            private UUID id;
            private String name;
            private String url;
            private List<Categories.SubCategory> subCategories;
            private Categories.Status status;
            private Instant createdAt;
            private Instant updatedAt;
        }
    }
}
