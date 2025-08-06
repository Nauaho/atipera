package com.example.atipera.exception;

import com.example.atipera.exception.exceptions.GitHubApiRateLimitExceededException;
import com.example.atipera.exception.exceptions.GitHubUserNotFoundException;
import com.example.atipera.exception.exceptions.UnexpectedResponseTypeException;
import com.example.atipera.models.dto.ErrorMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(GitHubUserNotFoundException.class)
    public ResponseEntity<ErrorMessage> handleUserNotFound(GitHubUserNotFoundException ex){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorMessage(ex.getMessage(), 404));
    }

    @ExceptionHandler(GitHubApiRateLimitExceededException.class)
    public ResponseEntity<ErrorMessage> handleRateLimitExceeded(GitHubApiRateLimitExceededException ex){
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErrorMessage(ex.getMessage(), 403));
    }

    @ExceptionHandler(UnexpectedResponseTypeException.class)
    public ResponseEntity<ErrorMessage> handleUnexpectedResponseType(UnexpectedResponseTypeException ex){
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorMessage(ex.getMessage(), 500));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorMessage> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorMessage("An unexpected error occurred. "+ex.getMessage(), 500));
    }
}
