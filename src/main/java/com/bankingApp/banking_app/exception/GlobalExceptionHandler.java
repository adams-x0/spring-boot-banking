package com.bankingApp.banking_app.exception;

import com.bankingApp.banking_app.controller.dto.ApiErrorDTO;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
//import org.springframework.security.authentication.password.CompromisedPasswordException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

//This tells Spring:
//
//        "Watch all controllers. If an exception is thrown, see if one of my @ExceptionHandler methods can handle it."
@RestControllerAdvice
public class GlobalExceptionHandler {

//    If validation fails (DTO), call this method.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDTO> handleValidation(
            MethodArgumentNotValidException exception
    ) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.putIfAbsent(
                    error.getField(),
                    error.getDefaultMessage()
                )
        );

        return ResponseEntity.badRequest().body(
                new ApiErrorDTO(
                        "VALIDATION FAILED",
                        "Please correct the incorrect fields.",
                        fieldErrors
                )
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorDTO> handleUnreadableRequest(
            HttpMessageNotReadableException exception
    ) {
        return error(
            HttpStatus.BAD_REQUEST,
            "INVALID_REQUEST",
                "Request body is missing or contains invalid JSON."
        );
    }

    @ExceptionHandler(DuplicateUsernameException.class)
    public ResponseEntity<ApiErrorDTO> handleDuplicateUsername(
            DuplicateUsernameException exception
    ) {
        return error(
                HttpStatus.CONFLICT,
                "USERNAME_TAKEN",
                exception.getMessage()
        );
    }

//    @ExceptionHandler(CompromisedPasswordException.class)
//    public ResponseEntity<ApiErrorDTO> handleCompromisedPassword(
//            CompromisedPasswordException exception
//    ) {
//        return error(
//                HttpStatus.BAD_REQUEST,
//                "PASSWORD_COMPROMISED",
//                "This password has appeared in a data breach. "
//                    + "Please choose a different password."
//        );
//    }

    @ExceptionHandler(PasswordCheckUnavailableException.class)
    public ResponseEntity<ApiErrorDTO> handlePasswordCheckUnavailable(
            PasswordCheckUnavailableException exception
    ) {
        return error(
                HttpStatus.SERVICE_UNAVAILABLE,
                "PASSWORD_CHECK_UNAVAILABLE",
                exception.getMessage()
        );
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiErrorDTO> handleDatabaseFailure(
            DataAccessException exception
    ) {
//        Do not expose SQL, constraint details, or connection information.
        return error(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "DATABASE_ERROR",
                "The registration could not be completed."
        );
    }



    private ResponseEntity<ApiErrorDTO> error(
            HttpStatus status,
            String code,
            String message
    ) {
        return ResponseEntity.status(status).body(
                new ApiErrorDTO(code, message, Map.of())
        );
    }



//    DO NOT REMOVE THIS HANDLER, it repalces generic JSON error response for a custom msg.
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiErrorDTO> handleBadRequest(
            BadRequestException exception
    ) {
        return error(
                HttpStatus.BAD_REQUEST,
                "BAD_REQUEST",
                exception.getMessage()
        );
    }
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiErrorDTO> handleUnauthorized(
            UnauthorizedException exception
    ) {
        return error(
                HttpStatus.FORBIDDEN,
                "UNAUTHORIZED",
                exception.getMessage()
        );
    }
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorDTO> handleNotFound(
            ResourceNotFoundException exception
    ) {
        return error(
                HttpStatus.NOT_FOUND,
                "RESOURCE_NOT_FOUND",
                exception.getMessage()
        );
    }
}
