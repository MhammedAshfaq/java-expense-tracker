package com.ashfaq.Expense_track_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.ashfaq.Expense_track_api.common.ApiResponse;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<?>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.fail(ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleGeneric(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.fail("Something went wrong: " + ex.getMessage()));
    }

    // @ResponseStatus(HttpStatus.NOT_FOUND)
    // public class ResourceNotFoundException extends RuntimeException {
    //     public ResourceNotFoundException(String message) {
    //         super(message);
    //     }
    // }

    // @ExceptionHandler(ResourceNotFoundException.class)
    // public ResponseEntity<ApiResponse<Void>> handleNotFound(ResourceNotFoundException ex) {
    //     return ResponseEntity.status(HttpStatus.NOT_FOUND)
    //             .body(new ApiResponse<>(false, ex.getMessage(), null));
    // }
}
