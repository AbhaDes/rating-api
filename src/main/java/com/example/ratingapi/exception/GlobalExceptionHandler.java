package com.example.ratingapi.exception;
import java.util.NoSuchElementException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;;

@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArg(IllegalArgumentException ex){
        ApiError error = new ApiError("Invalid Argument", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiError> handleNullEntity(NoSuchElementException ex){
        ApiError error = new ApiError("Not Found", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex){
        ex.printStackTrace();
        ApiError error = new ApiError("Server error", "Something went wrong");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> illegalState(IllegalStateException ex){
        ApiError error = new ApiError("No existing rating found for user", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(MethodArgumentNotValidException ex) {
        System.out.println(">> Caught validation error: " + ex.getMessage());
        List<String> errors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(err -> err.getField() + ": " + err.getDefaultMessage())
            .toList();

        ApiError error = new ApiError("Validation failed", String.join("; ", errors));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
