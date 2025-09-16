package com.ashfaq.Expense_track_api.mapper;

import com.ashfaq.Expense_track_api.model.Categories;
import com.ashfaq.Expense_track_api.model.Transaction;
import com.ashfaq.Expense_track_api.model.User;
import com.ashfaq.Expense_track_api.transactions.dto.TransactionResponse;

public class TransactionMapper {
    public static TransactionResponse.TransactionCreateResponse toCreateResponse(Transaction txn) {
        User user = txn.getUser();
        Categories category = txn.getCategory();

        return new TransactionResponse.TransactionCreateResponse(
                txn.getId(),
                txn.getTxnId(),
                txn.getType(),
                txn.getAmount(),
                txn.getSubCategoryName(),
                txn.getDescription(),
                txn.getStatus(),
                txn.getCreatedAt(),
                new TransactionResponse.UserSummary(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getCreatedAt()),
                new TransactionResponse.CategorySummary(
                        category.getId(),
                        category.getName(),
                        category.getSubCategories(),
                        category.getCreatedAt()
                ));
    }

    public static TransactionResponse.TransactionUpdateResponse toUpdateResponse(Transaction txn) {
        User user = txn.getUser();
        Categories category = txn.getCategory();

        return new TransactionResponse.TransactionUpdateResponse(
                txn.getId(),
                txn.getTxnId(),
                txn.getType(),
                txn.getAmount(),
                txn.getSubCategoryName(),
                txn.getDescription(),
                txn.getStatus(),
                txn.getCreatedAt(),
                new TransactionResponse.UserSummary(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getCreatedAt()),
                new TransactionResponse.CategorySummary(
                        category.getId(),
                        category.getName(),
                        category.getSubCategories(),
                        category.getCreatedAt()
                ));
    }

    public static TransactionResponse.GetAllTransactionResponse.TransactionSummary toSummary(Transaction txn) {
        return new TransactionResponse.GetAllTransactionResponse.TransactionSummary(
                txn.getId(),
                txn.getTxnId(),
                txn.getType(),
                txn.getAmount(),
                txn.getSubCategoryName(),
                txn.getDescription(),
                txn.getStatus(),
                txn.getCreatedAt(),
                new TransactionResponse.UserSummary(
                        txn.getUser().getId(),
                        txn.getUser().getName(),
                        txn.getUser().getEmail(),
                        txn.getUser().getCreatedAt()
                ),
                new TransactionResponse.CategorySummary(
                        txn.getCategory().getId(),
                        txn.getCategory().getName(),
                        txn.getCategory().getSubCategories(),
                        txn.getCategory().getCreatedAt()
                )
        );
    }
}
