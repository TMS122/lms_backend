package com.example.sms.Controllers;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Handle all data integrity violations
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        logger.error("Database integrity violation", ex);
        String constraintMessage = parseConstraintViolation(ex);
        return new ResponseEntity<>(
                new ErrorResponse("DATA_VALIDATION_FAILED", constraintMessage),
                HttpStatus.BAD_REQUEST
        );
    }

    // Generic exception handler
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        logger.error("Unexpected error occurred", ex);
        return new ResponseEntity<>(
                new ErrorResponse("INTERNAL_ERROR", "An unexpected error occurred"),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }

    // Parse constraint violation from exception
    private String parseConstraintViolation(DataIntegrityViolationException ex) {
        Throwable cause = ex.getMostSpecificCause();
        String message = cause.getMessage();

        // Handle unique constraints
        if (message.contains("UNIQUE") || message.contains("unique")) {
            return "Duplicate value violates uniqueness constraint";
        }
        // Handle foreign key constraints
        else if (message.contains("FOREIGN KEY") || message.contains("foreign key")) {
            return "Invalid reference: Related entity does not exist";
        }
        // Handle not-null constraints
        else if (message.contains("NULL") || message.contains("not-null")) {
            return "Required field cannot be empty";
        }
        // Extract constraint name using regex fallback
        else {
            Matcher matcher = Pattern.compile("constraint [\"']?([^\\s\"']+)").matcher(message);
            if (matcher.find()) {
                return "Validation failed for constraint: " + matcher.group(1);
            }
        }
        return "Data validation failed";
    }

    // Standardized error response structure
    static class ErrorResponse {
        private final String code;
        private final String message;

        public ErrorResponse(String code, String message) {
            this.code = code;
            this.message = message;
        }

        // Getters for JSON serialization
        public String getCode() { return code; }
        public String getMessage() { return message; }
    }
}