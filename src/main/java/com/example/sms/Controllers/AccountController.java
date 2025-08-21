package com.example.sms.Controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.sms.DTO.AccountCreationRequest;
import com.example.sms.DTO.LoginRequest;
import com.example.sms.DTO.EmailRequest;
import com.example.sms.DTO.CodeRequest;
import com.example.sms.DTO.PasswordResetWithTokenRequest;
import com.example.sms.Models.Account;
import com.example.sms.Services.AccountService;
import com.example.sms.Services.ResponseService;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @PostMapping
    public ResponseEntity<?> createAccountByNationalId(@RequestBody AccountCreationRequest request) {
        try {
            // Validate input
            if (request.getNationalId() == null || request.getNationalId().isEmpty()) {
                throw new IllegalArgumentException("National ID is required");
            }
            if (request.getEmail() == null || request.getEmail().isEmpty()) {
                throw new IllegalArgumentException("Email is required");
            }
            if (request.getPassword() == null || request.getPassword().isEmpty()) {
                throw new IllegalArgumentException("Password is required");
            }

            // Create account and send verification email
            Account account = accountService.createAccountByNationalId(
                    request.getNationalId(),
                    request.getEmail(),
                    request.getPassword());

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Account created successfully. Please check your email for verification.");
            response.put("accountId", account.getAccountId());
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseService.createErrorResponse("An unexpected error occurred"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getAccountById(@PathVariable Integer id) {
        try {
            if (id == null || id <= 0) {
                throw new IllegalArgumentException("Invalid account ID");
            }

            Optional<Account> account = accountService.getAccountById(id);
            if (account.isPresent())
                return ResponseEntity.ok(account);
            else
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ResponseService.createErrorResponse("Account record not found with ID: " + id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseService.createErrorResponse("Failed to retrieve account"));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllAccounts() {
        try {
            List<Account> accounts = accountService.getAllAccounts();
            return ResponseEntity.ok(accounts);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseService.createErrorResponse("Failed to retrieve accounts"));
        }
    }

    /**
     * Enhanced password reset request endpoint with better validation and security
     */
    @PostMapping("/request-reset")
    public ResponseEntity<?> requestPasswordReset(@RequestBody EmailRequest request) {
        try {
            // Validate email input
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                throw new IllegalArgumentException("Email address is required");
            }
            
            String email = request.getEmail().trim().toLowerCase();
            
            // Basic email format validation
            if (!email.contains("@") || !email.contains(".")) {
                throw new IllegalArgumentException("Please provide a valid email address");
            }
            
            // Send verification code
            accountService.sendPasswordResetVerificationCode(email);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Verification code has been sent to your email address");
            response.put("email", email);
            response.put("expiresIn", "1 minutes");
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseService.createErrorResponse("Failed to process password reset request. Please try again later."));
        }
    }

    /**
     * Enhanced verification code validation endpoint with proper email linking
     */
    @PostMapping("/verify-reset-code")
    public ResponseEntity<?> verifyResetCode(@RequestBody CodeRequest request) {
        try {
            // Validate inputs
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                throw new IllegalArgumentException("Email address is required");
            }
            if (request.getCode() == null || request.getCode().trim().isEmpty()) {
                throw new IllegalArgumentException("Verification code is required");
            }
            
            String email = request.getEmail().trim().toLowerCase();
            String code = request.getCode().trim();
            
            // Verify the code is valid for this email
            boolean isValid = accountService.verifyResetCode(email, code);
            
            if (isValid) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Verification code is valid");
                response.put("email", email);
                response.put("verified", true);
                
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest()
                        .body(ResponseService.createErrorResponse("Invalid verification code"));
            }
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseService.createErrorResponse("Failed to verify code. Please try again."));
        }
    }

    /**
     * Simplified password reset endpoint using verification code
     */
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPasswordWithVerification(@RequestBody PasswordResetWithTokenRequest request) {
        try {
            // Validate inputs
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                throw new IllegalArgumentException("Email address is required");
            }
            if (request.getVerificationCode() == null || request.getVerificationCode().trim().isEmpty()) {
                throw new IllegalArgumentException("Verification code is required");
            }
            if (request.getNewPassword() == null || request.getNewPassword().trim().isEmpty()) {
                throw new IllegalArgumentException("New password is required");
            }
            
            String email = request.getEmail().trim().toLowerCase();
            String verificationCode = request.getVerificationCode().trim();
            String newPassword = request.getNewPassword();
            
            // Reset password using verification code
            accountService.resetPasswordWithVerification(email, verificationCode, newPassword);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Password has been reset successfully");
            response.put("email", email);
            response.put("resetAt", new java.util.Date());
            
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseService.createErrorResponse("Failed to reset password. Please try again."));
        }
    }

    @PutMapping
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> request) {
        try {
            // Extract fields from request
            String email = request.get("email");
            String currentPassword = request.get("currentPassword");
            String newPassword = request.get("newPassword");

            // Validate inputs
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("message", "Email is required")
                );
            }
            if (currentPassword == null || currentPassword.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("message", "Current password is required")
                );
            }
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("message", "New password is required")
                );
            }

            // Call the service method
            accountService.changePassword(email, currentPassword, newPassword);

            return ResponseEntity.ok(
                    Map.of("message", "Password changed successfully")
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage())
            );
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("message", e.getMessage())
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    Map.of("message", "Failed to change password: " + e.getMessage())
            );
        }
    }
    
    @PutMapping("/deactivate/{id}")
    public ResponseEntity<?> deactivateAccount(@PathVariable Integer id) {
        try {
            if (id == null || id <= 0) {
                throw new IllegalArgumentException("Invalid account ID");
            }

            accountService.deactivateAccount(id);
            return ResponseEntity.ok(ResponseService.createSuccessResponse("Account has been deactivated", id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseService.createErrorResponse("Failed to deactivate account"));
        }
    }

    @PutMapping("/activate/{id}")
    public ResponseEntity<?> activateAccount(@PathVariable Integer id) {
        try {
            if (id == null || id <= 0) {
                throw new IllegalArgumentException("Invalid account ID");
            }

            accountService.activateAccount(id);
            return ResponseEntity.ok(ResponseService.createSuccessResponse("Account has been activated", 1));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseService.createErrorResponse("Failed to activate account"));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest data) {
        Optional<Map<String, Object>> response = accountService.login(data.getEmail(), data.getPassword());

        if (response != null) {
            return ResponseEntity.ok(response);
        } else {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Invalid credentials or account not found");
            errorResponse.put("status", "error");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }
    @GetMapping("/count")
    public ResponseEntity<?> getCount() {
        try {
            Long count = accountService.getCountOfAccounts();
            return ResponseEntity.ok(Map.of("count", count));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseService.createErrorResponse("Failed to get account count"));
        }
    }
    @GetMapping("/user/{id}")
    public ResponseEntity<?> getByUserId(@PathVariable Integer id) {
        try {
            if (id == null || id <= 0) {
                throw new IllegalArgumentException("Invalid user ID");
            }

            Optional<Account> account = accountService.findByUserId(id);
            if (account.isPresent())
                return ResponseEntity.ok(account);
            else
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ResponseService.createErrorResponse("Account record not found with ID: " + id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ResponseService.createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ResponseService.createErrorResponse("Failed to retrieve account"));
        }
    }
}