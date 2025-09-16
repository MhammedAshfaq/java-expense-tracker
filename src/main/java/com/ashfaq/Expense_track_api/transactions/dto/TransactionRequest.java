package com.ashfaq.Expense_track_api.transactions.dto;

import java.time.Instant;

import com.ashfaq.Expense_track_api.model.Transaction;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.UUID;
import java.math.BigDecimal;

public class TransactionRequest {

    @Data
    public static class CreateTransactionRequest {
        @NotBlank(message = "User ID is required")
        private UUID userId;

        @NotBlank(message = "Category ID is required")
        private UUID categoryId;

        @NotBlank(message = "Sub category Name is required")
        private String subCategoryName;

        private String description;

        @NotBlank(message = "Type is required")
        private Transaction.TransactionType type;

        @NotBlank(message = "Amount is required")
        private BigDecimal amount;
    }

    @Data
    public static class EditTransactionRequest {
        private String subCategoryName;
        private String description;
        private Transaction.TransactionType type;
        private BigDecimal amount;
        private Transaction.Status status;
    }

    @Data
    public static class DeleteTransactionRequest {
        @NotBlank(message = "User ID is required")
        private UUID userId;
    }

    @Data
    public static class GetAllTransactionRequest {
        private String search;
        private Integer pageIndex;
        private Integer pageSize;
        private Instant startDate;
        private Instant endDate;
        private UUID userId;
    }
}
