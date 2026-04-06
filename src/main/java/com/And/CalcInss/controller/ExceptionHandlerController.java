package com.And.CalcInss.controller;

import com.And.CalcInss.controller.dto.ErrorResponse;
import com.And.CalcInss.exceptions.SalarioNegatigoException;
import com.And.CalcInss.exceptions.WorkerException;
import com.And.CalcInss.exceptions.WorkerNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ExceptionHandlerController {

    @ExceptionHandler(WorkerException.class)
    public ResponseEntity<ErrorResponse> handleWorkerException(WorkerException ex) {
        return ResponseEntity.badRequest().body(
            ErrorResponse.builder()
                .message(ex.getMessage())
                .errorCode(HttpStatus.BAD_REQUEST.value())
                .timestamp(java.time.LocalDateTime.now())
                .build()
        );
    }
    @ExceptionHandler(WorkerNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleWorkerNotFoundException(WorkerNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            ErrorResponse.builder()
                .message(ex.getMessage())
                .errorCode(HttpStatus.NOT_FOUND.value())
                .timestamp(java.time.LocalDateTime.now())
                .build()
        );
    }
    @ExceptionHandler(SalarioNegatigoException.class)
    public ResponseEntity<ErrorResponse> handleSalarioNegatigoException(SalarioNegatigoException ex) {
        return ResponseEntity.badRequest().body(
            ErrorResponse.builder()
                .message(ex.getMessage())
                .errorCode(HttpStatus.BAD_REQUEST.value())
                .timestamp(java.time.LocalDateTime.now())
                .build()
        );
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            ErrorResponse.builder()
                    .message("Ocorreu um erro inesperado: " + ex.getMessage())
                    .errorCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .timestamp(java.time.LocalDateTime.now())
                    .build()
        );

    }
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            ErrorResponse.builder()
                    .message("Ocorreu um erro inesperado: " + ex.getMessage())
                    .errorCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .timestamp(java.time.LocalDateTime.now())
                    .build()
        );
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .reduce((msg1, msg2) -> msg1 + "; " + msg2)
                .orElse("Erro de validação");
        return ResponseEntity.badRequest().body(
            ErrorResponse.builder()
                    .message(errorMessage)
                    .errorCode(HttpStatus.BAD_REQUEST.value())
                    .timestamp(java.time.LocalDateTime.now())
                    .build()
        );
    }


}
