package com.ashfaq.Expense_track_api.transactions;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import com.ashfaq.Expense_track_api.auth.repository.UserRepository;
import com.ashfaq.Expense_track_api.categories.dto.response.CategoryResponse;
import com.ashfaq.Expense_track_api.categories.repository.CategoryRepository;
import com.ashfaq.Expense_track_api.common.ApiResponse;
import com.ashfaq.Expense_track_api.common.TxnIdGenerator;
import com.ashfaq.Expense_track_api.mapper.TransactionMapper;
import com.ashfaq.Expense_track_api.model.Categories;
import com.ashfaq.Expense_track_api.model.Transaction;
import com.ashfaq.Expense_track_api.model.User;
import com.ashfaq.Expense_track_api.transactions.dto.TransactionRequest;
import com.ashfaq.Expense_track_api.transactions.dto.TransactionResponse;
import com.ashfaq.Expense_track_api.transactions.repository.TransactionRepository;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionsService {

    @Autowired
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    // Create Transaction API
    public ApiResponse<TransactionResponse.TransactionCreateResponse> createTransaction(
            TransactionRequest.CreateTransactionRequest req) {

        User findUser = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Categories findCategory = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        Transaction transaction = new Transaction();
        transaction.setTxnId(TxnIdGenerator.generateTxnId());
        transaction.setSubCategoryName(req.getSubCategoryName());
        if (req.getDescription() != null && !req.getDescription().isBlank()) {
            transaction.setDescription(req.getDescription());
        }
        transaction.setType(req.getType());
        transaction.setAmount(req.getAmount());
        transaction.setUser(findUser);
        transaction.setCategory(findCategory);
        Transaction txnData = transactionRepository.save(transaction);

        TransactionResponse.TransactionCreateResponse response = TransactionMapper.toCreateResponse(txnData);
        return new ApiResponse<>(true, "Transaction created successfully", response);

    }

    // Edit Transaction API
    public ApiResponse<TransactionResponse.TransactionUpdateResponse> editTransaction(UUID id,
            TransactionRequest.EditTransactionRequest req) {
        Transaction findTxn = transactionRepository.findByIdAndStatus(id, Transaction.Status.ACTIVE)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        if (req.getAmount() != null) {
            findTxn.setAmount(req.getAmount());
        }

        if (req.getDescription() != null && !req.getDescription().isBlank()) {
            findTxn.setDescription(req.getDescription());
        }

        if (req.getType() != null) {
            findTxn.setType(req.getType());
        }

        if (req.getStatus() != null) {
            findTxn.setStatus(req.getStatus());
        }

        if (req.getSubCategoryName() != null && !req.getSubCategoryName().isBlank()) {
            findTxn.setSubCategoryName(req.getSubCategoryName());
        }
        Transaction updatedTxn = transactionRepository.save(findTxn);
        TransactionResponse.TransactionUpdateResponse response = TransactionMapper.toUpdateResponse(updatedTxn);
        return new ApiResponse<>(true, "Transaction updated successfully", response);
    }

    // Delete Transaction API
    public ApiResponse<Void> deleteTransaction(UUID id, TransactionRequest.DeleteTransactionRequest req) {
        Transaction findTxn = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));

        User findUser = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        findTxn.setStatus(Transaction.Status.DELETE);
        findTxn.setDeletedBy(findUser);
        findTxn.setDeletedAt(Instant.now());

        transactionRepository.save(findTxn);
        return new ApiResponse<>(true, "Transaction deleted succussfully", null);

    }

    // Get All Transaction API
    public ApiResponse<TransactionResponse.GetAllTransactionResponse> getAllTransactions(
            TransactionRequest.GetAllTransactionRequest req) {

        int pageIndex = (req.getPageIndex() != null) ? req.getPageIndex() : 0;
        int pageSize = (req.getPageSize() != null) ? req.getPageSize() : 10;
        Pageable pageable = PageRequest.of(pageIndex, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        Specification<Transaction> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Search filter
            if (req.getSearch() != null && !req.getSearch().isBlank()) {
                String likePattern = "%" + req.getSearch().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("subCategoryName")), likePattern),
                        cb.like(cb.lower(root.get("txnId")), likePattern)));
            }

            // Date range filter
            if (req.getStartDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), req.getStartDate()));
            }
            if (req.getEndDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), req.getEndDate()));
            }

            if (req.getUserId() != null) {
                predicates.add(cb.equal(root.get("user").get("id"), req.getUserId()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Transaction> transactionPage = transactionRepository.findAll(spec, pageable);
        System.out.println("-----" + transactionPage.getContent());
        if (transactionPage.isEmpty()) {
            return new ApiResponse<>(true, "No users found", new TransactionResponse.GetAllTransactionResponse(
                    List.of(), 0, 0, pageIndex));
        }

        List<TransactionResponse.GetAllTransactionResponse.TransactionSummary> transactionSummaries = transactionPage
                .getContent()
                .stream()
                .map(TransactionMapper::toSummary) // ✅ moved to mapper
                .toList();

        TransactionResponse.GetAllTransactionResponse response = new TransactionResponse.GetAllTransactionResponse(
                transactionSummaries,
                transactionPage.getTotalElements(),
                transactionPage.getTotalPages(),
                transactionPage.getNumber());

        return new ApiResponse<>(true, "Transactions fetched successfully", response);
    }

}
