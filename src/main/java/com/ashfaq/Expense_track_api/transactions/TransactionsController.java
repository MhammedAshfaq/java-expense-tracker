package com.ashfaq.Expense_track_api.transactions;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ashfaq.Expense_track_api.common.ApiResponse;
import com.ashfaq.Expense_track_api.transactions.dto.TransactionRequest;
import com.ashfaq.Expense_track_api.transactions.dto.TransactionResponse;

import jakarta.websocket.server.PathParam;

@RestController
@RequestMapping("/api/transaction")
public class TransactionsController {

    private final TransactionsService transactionsService;

    public TransactionsController(TransactionsService transactionsService) {
        this.transactionsService = transactionsService;
    }

    // POST:- Create Transaction API
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<TransactionResponse.TransactionCreateResponse>> createTransaction(
            @RequestBody TransactionRequest.CreateTransactionRequest req) {
        return ResponseEntity.ok(transactionsService.createTransaction(req));
    }

    // PATCH:- Edit Transaction API
    @PatchMapping("/edit/{id}")
    public ResponseEntity<ApiResponse<TransactionResponse.TransactionUpdateResponse>> editTransaction(
            @PathVariable UUID id, @RequestBody TransactionRequest.EditTransactionRequest req) {
        return ResponseEntity.ok(transactionsService.editTransaction(id, req));
    }

    // // DELETE:- Delete Transaction API
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse> deleteTransaction(@PathVariable UUID id, @RequestBody TransactionRequest.DeleteTransactionRequest req) {
        return ResponseEntity.ok(transactionsService.deleteTransaction(id,req));
    }

    // // POST:- Get All Transaction API
    @PostMapping("/list")
    public ResponseEntity<ApiResponse<TransactionResponse.GetAllTransactionResponse>> getAllTransactions(
            @RequestBody TransactionRequest.GetAllTransactionRequest req) {
        return ResponseEntity.ok(transactionsService.getAllTransactions(req));
    }

}
