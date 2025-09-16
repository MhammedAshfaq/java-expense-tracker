package com.ashfaq.Expense_track_api.transactions.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.ashfaq.Expense_track_api.model.Categories;
import com.ashfaq.Expense_track_api.model.Transaction;
import com.ashfaq.Expense_track_api.model.Transaction.TransactionType;

import lombok.AllArgsConstructor;
import lombok.Data;

public class TransactionResponse {

    @Data
    @AllArgsConstructor
    public static class TransactionCreateResponse {
        private UUID id;
        private String txnId;
        private TransactionType type;
        private BigDecimal amount;
        private String subCategoryName;
        private String description;
        private Transaction.Status status;
        private Instant createdAt;
        private UserSummary user;
        private CategorySummary category;
    }

    @Data
    @AllArgsConstructor
    public static class TransactionUpdateResponse {
        private UUID id;
        private String txnId;
        private TransactionType type;
        private BigDecimal amount;
        private String subCategoryName;
        private String description;
        private Transaction.Status status;
        private Instant createdAt;
        private UserSummary user;
        private CategorySummary category;

    }

    @Data
    @AllArgsConstructor
    public static class GetAllTransactionResponse {
        private List<TransactionSummary> transactions;
        private long totalElements;
        private int totalPages;
        private int currentPage;

        @Data
        @AllArgsConstructor
        public static class TransactionSummary {
            private UUID id;
            private String txnId;
            private TransactionType type;
            private BigDecimal amount;
            private String subCategoryName;
            private String description;
            private Transaction.Status status;
            private Instant createdAt;
            private UserSummary user;
            private CategorySummary category;

        }

    }

    @Data
    @AllArgsConstructor
    public static class UserSummary {
        private UUID id;
        private String name;
        private String email;
        private Instant createdAt;
    }

    @Data
    @AllArgsConstructor
    public static class CategorySummary {
        private UUID id;
        private String name;
        private List<Categories.SubCategory> subCategories;
        private Instant createdAt;
    }

}
