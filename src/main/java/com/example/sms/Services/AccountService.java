package com.example.sms.Services;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.security.SecureRandom;

import com.example.sms.Configs.EmailSender;
import com.example.sms.Configs.JWTUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.sms.Models.Account;
import com.example.sms.Models.User;
import com.example.sms.Models.VerificationToken;
import com.example.sms.Repositories.AccountRepository;
import com.example.sms.Repositories.UserRepository;
import com.example.sms.Repositories.VerificationTokenRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private EmailSender emailSender;
    @Autowired
    private VerificationTokenRepository verificationTokenRepository;

    @Transactional
    public Account createAccountByNationalId(String nationalId, String email, String password) {
        // Find user
        User user = userRepository.findByNationalId(nationalId)
                .orElseThrow(() -> new RuntimeException("User not found with national ID: " + nationalId));

        // Verify account doesn't exist
        if (user.getAccount() != null) {
            throw new RuntimeException("User already has an account");
        }

        // Create account
        Account account = new Account();
        account.setEmail(email);
        account.setPassword(passwordEncoder.encode(password));
        account.setStatus("Active");
        account.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));

        // Save the account
        Account savedAccount = accountRepository.save(account);

        // Update the user with the account reference
        user.setAccount(savedAccount);
        userRepository.save(user);

        // Send verification email
        sendVerificationEmail(savedAccount);

        return savedAccount;
    }

    public void sendVerificationEmail(Account account) {
        // Create verification token
        VerificationToken verificationToken = new VerificationToken();
        verificationToken.setToken(UUID.randomUUID().toString());
        verificationToken.setAccount(account);
        verificationToken.setExpiryDate(calculateExpiryDate(24 * 60)); // 24 hours
        verificationTokenRepository.save(verificationToken);

        // Create verification link
        String verificationLink = "http://localhost:8080/api/v1/accounts/verify/" + verificationToken.getToken();

        // Create email content
        String emailContent = String.format("""
                <!DOCTYPE html>
                <html>
                <head>
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <style>
                        body {
                            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                            line-height: 1.6;
                            color: #333;
                            margin: 0;
                            padding: 0;
                            background-color: #f5f5f5;
                        }
                        .email-container {
                            max-width: 600px;
                            margin: 20px auto;
                            border-radius: 10px;
                            overflow: hidden;
                            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
                        }
                        .header {
                            background-color: #d32f2f;
                            color: white;
                            padding: 25px;
                            text-align: center;
                        }
                        .header h2 {
                            margin: 0;
                            font-size: 24px;
                            font-weight: 600;
                        }
                        .content {
                            padding: 30px;
                            background-color: white;
                        }
                        .content h3 {
                            color: #d32f2f;
                            margin-top: 0;
                            font-size: 20px;
                        }
                        .content p {
                            margin-bottom: 15px;
                            font-size: 16px;
                        }
                        .button {
                            display: inline-block;
                            padding: 12px 25px;
                            background-color: #d32f2f;
                            color: white !important;
                            text-decoration: none;
                            border-radius: 5px;
                            font-weight: 600;
                            margin: 20px 0;
                            text-align: center;
                            transition: background-color 0.3s ease;
                        }
                        .button:hover {
                            background-color: #b71c1c;
                        }
                        .button-container {
                            text-align: center;
                            margin: 25px 0;
                        }
                        .footer {
                            padding: 20px;
                            background-color: #f5f5f5;
                            text-align: center;
                            font-size: 12px;
                            color: #777;
                            border-top: 1px solid #e0e0e0;
                        }
                        @media only screen and (max-width: 600px) {
                            .email-container {
                                margin: 0;
                                border-radius: 0;
                            }
                            .content {
                                padding: 20px;
                            }
                            .button {
                                padding: 10px 20px;
                                font-size: 14px;
                            }
                        }
                        .divider {
                            height: 1px;
                            background-color: #e0e0e0;
                            margin: 20px 0;
                        }
                        .highlight-box {
                            background-color: #ffebee;
                            border-left: 4px solid #d32f2f;
                            padding: 15px;
                            margin: 20px 0;
                            border-radius: 0 4px 4px 0;
                        }
                    </style>
                </head>
                <body>
                    <div class="email-container">
                        <div class="header">
                            <h2>LMS Team Platform</h2>
                        </div>
                        <div class="content">
                            <h3>Welcome!</h3>
                            <p>Thank you for registering. Please click the button below to verify your account:</p>
                            <div class="button-container">
                                <a href="%s" class="button">Verify Account</a>
                            </div>
                            <p>If the button doesn't work, copy and paste this link into your browser:</p>
                            <p><small>%s</small></p>
                            <div class="divider"></div>
                            <p>Best regards,</p>
                            <p><strong>The LMS Team</strong></p>
                        </div>
                        <div class="footer">
                            <p>© 2025 LMS Team Platform. All rights reserved.</p>
                            <p>This is an automated message, please do not reply directly to this email.</p>
                        </div>
                    </div>
                </body>
                </html>
                """, verificationLink, verificationLink);

        // Send email using your existing EmailSender
        emailSender.sendHtmlEmail(
                account.getEmail(),
                "Verify Your LMS Platform Account",
                emailContent);
    }

private java.sql.Timestamp calculateExpiryDate(int expiryTimeInMinutes) {
    Calendar cal = Calendar.getInstance();
    cal.setTime(new java.util.Date());
    cal.add(Calendar.MINUTE, expiryTimeInMinutes);
    return new java.sql.Timestamp(cal.getTimeInMillis());
}

    // Retrieve an account by user ID
    public Optional<Account> getAccountById(Integer userId) {
        return accountRepository.findById(userId);
    }

    // Retrieve all accounts
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // Delete an account by user ID
    public void deactivateAccount(Integer userId) {
        Account account = accountRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Account not found with userId: " + userId));

        account.setStatus("Inactive");
        accountRepository.save(account); // save the updated account
    }

    public void activateAccount(Integer userId) {
        Account account = accountRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Account not found with userId: " + userId));

        account.setStatus("Active");
        accountRepository.save(account); // save the updated account
    }
    public void sendPasswordResetEmail(Account account) {
    // Create reset token
    VerificationToken resetToken = new VerificationToken();
    resetToken.setToken(UUID.randomUUID().toString());
    resetToken.setAccount(account);
    resetToken.setExpiryDate(calculateExpiryDate(60)); // 1 hour expiry
    verificationTokenRepository.save(resetToken);

    // Create reset link with account ID
    String resetLink = String.format("http://localhost:8080/reset-password?token=%s&accountId=%d",
        resetToken.getToken(),
        account.getAccountId());

    // Email content with account ID reference
    String emailContent = String.format("""
        <div class="content">
            <h3>Password Reset Request</h3>
            <p>Hello %s,</p>
            <p>We received a request to reset your password (Account ID: %d).</p>
            
            <div class="button-container">
                <a href="%s" class="button">Reset Password</a>
            </div>
            
            <div class="highlight-box">
                <p><strong>Security Notice:</strong> This link will expire in 1 hour.</p>
                <p>If you didn't request this change, please contact support immediately.</p>
            </div>
        </div>
        """,
        account.getEmail(),
        account.getAccountId(),
        resetLink
    );

    emailSender.sendHtmlEmail(
        account.getEmail(),
        "Password Reset Request for Account ID: " + account.getAccountId(),
        emailContent
    );
}
    // Generates a reset token (UUID) for a valid verification code
    public String generateResetTokenForCode(String code) {
        VerificationToken codeToken = verificationTokenRepository.findByToken(code);
        if (codeToken == null) {
            throw new RuntimeException("Invalid verification code");
        }
        if (codeToken.getExpiryDate().before(new java.util.Date())) {
            throw new RuntimeException("Verification code has expired");
        }
        // Generate a new reset token (UUID)
        String resetToken = UUID.randomUUID().toString();
        VerificationToken resetTokenEntity = new VerificationToken();
        resetTokenEntity.setToken(resetToken);
        resetTokenEntity.setAccount(codeToken.getAccount());
        resetTokenEntity.setExpiryDate(calculateExpiryDate(15)); // 15 minutes expiry
        verificationTokenRepository.save(resetTokenEntity);
        return resetToken;
    }

    // Resets password using only the reset token and new password
    public void resetPasswordWithToken(String resetToken, Integer accountId, String newPassword) {
        VerificationToken tokenEntity = verificationTokenRepository.findByToken(resetToken);
        if (tokenEntity == null) {
            throw new RuntimeException("Invalid or expired reset token");
        }
        if (tokenEntity.getExpiryDate().before(new java.util.Date())) {
            throw new RuntimeException("Reset token has expired");
        }
        Account account = tokenEntity.getAccount();
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
        account.setPassword(passwordEncoder.encode(newPassword));
        account.setLastReset(Timestamp.valueOf(LocalDateTime.now()));
        accountRepository.save(account);
        // Delete the used reset token
        verificationTokenRepository.delete(tokenEntity);
        // Send confirmation email
        sendPasswordChangeConfirmation(account);
    }

/**
 * Enhanced password reset verification code generation with security best practices
 * @param email The user's email address
 */
public void sendPasswordResetVerificationCode(String email) {
    // Validate email format
    if (email == null || email.trim().isEmpty() || !email.contains("@")) {
        throw new IllegalArgumentException("Invalid email address");
    }

    // Find account by email
    Account account = accountRepository.findByEmail(email.trim().toLowerCase())
            .orElseThrow(() -> new RuntimeException("Account not found with email: " + email));

    // Check if account is active
    if (!"Active".equals(account.getStatus())) {
        throw new RuntimeException("Account is not active. Please contact support.");
    }

    // Check for rate limiting - prevent spam (3-minute cooldown)
    if (hasRecentResetRequest(account)) {
        throw new RuntimeException("Please wait 3 minutes before requesting another reset code");
    }
    // Clean up tokens older than the cooldown window
    cleanupExpiredTokens(account);

    // Generate a secure 6-digit verification code
    String verificationCode = generateSecureVerificationCode();

    // Create verification token with the code
    VerificationToken verificationToken = new VerificationToken();
    verificationToken.setToken(verificationCode);
    verificationToken.setAccount(account);
    verificationToken.setExpiryDate(calculateExpiryDate(1)); // 1 minute expiry for enhanced security
    verificationTokenRepository.save(verificationToken);

    // Send the verification code via email
    sendPasswordResetEmail(account, verificationCode);
}

/**
 * Generate a secure 6-digit verification code
 */
private String generateSecureVerificationCode() {
    Random random = new SecureRandom();
    return String.format("%06d", random.nextInt(1000000));
}

/**
 * Check if there's a recent reset request to prevent spam
 */
private boolean hasRecentResetRequest(Account account) {
    // 3-minute cooldown based on the most recent token's creation time
    // We infer creation time as (expiryDate - EXPIRY_MINUTES)
    final int EXPIRY_MINUTES = 1; // must match calculateExpiryDate usage for reset code
    final int COOLDOWN_MINUTES = 3;

    List<VerificationToken> tokens = verificationTokenRepository.findByAccount(account);
    if (tokens == null || tokens.isEmpty()) return false;

    VerificationToken latest = tokens.stream()
            .max(Comparator.comparing(VerificationToken::getExpiryDate))
            .orElse(null);
    if (latest == null || latest.getExpiryDate() == null) return false;

    LocalDateTime inferredCreatedAt = latest.getExpiryDate().toLocalDateTime().minusMinutes(EXPIRY_MINUTES);
    LocalDateTime allowedAt = inferredCreatedAt.plusMinutes(COOLDOWN_MINUTES);
    return LocalDateTime.now().isBefore(allowedAt);
}

/**
 * Clean up expired tokens for the account
 */
private void cleanupExpiredTokens(Account account) {
    // Keep tokens within the cooldown window so rate limiting can be enforced even after expiry
    final int EXPIRY_MINUTES = 1;
    final int COOLDOWN_MINUTES = 3;
    // Tokens older than (creation + COOLDOWN) can be removed.
    // Since expiry = creation + EXPIRY, remove if expiry < now - (COOLDOWN - EXPIRY)
    int minutesAfterExpiryToKeep = Math.max(COOLDOWN_MINUTES - EXPIRY_MINUTES, 0);
    LocalDateTime threshold = LocalDateTime.now().minusMinutes(minutesAfterExpiryToKeep);

    List<VerificationToken> tokens = verificationTokenRepository.findByAccount(account);
    if (tokens == null || tokens.isEmpty()) return;

    List<VerificationToken> toDelete = new ArrayList<>();
    for (VerificationToken vt : tokens) {
        if (vt.getExpiryDate() == null) {
            toDelete.add(vt);
            continue;
        }
        if (vt.getExpiryDate().toLocalDateTime().isBefore(threshold)) {
            toDelete.add(vt);
        }
    }
    if (!toDelete.isEmpty()) {
        verificationTokenRepository.deleteAll(toDelete);
    }
}

/**
 * Validate password strength according to security requirements
 * @param password The password to validate
 */
private void validatePasswordStrength(String password) {
    if (password == null || password.length() < 8) {
        throw new IllegalArgumentException("Password must be at least 8 characters long");
    }
    
    // Check for at least one uppercase letter
    if (!password.matches(".*[A-Z].*")) {
        throw new IllegalArgumentException("Password must contain at least one uppercase letter");
    }
    
    // Check for at least one lowercase letter
    if (!password.matches(".*[a-z].*")) {
        throw new IllegalArgumentException("Password must contain at least one lowercase letter");
    }
    
    // Check for at least one digit
    if (!password.matches(".*\\d.*")) {
        throw new IllegalArgumentException("Password must contain at least one number");
    }
    
    // Check for at least one special character
    if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
        throw new IllegalArgumentException("Password must contain at least one special character");
    }
}

/**
 * Send password reset email with enhanced security messaging
 */
private void sendPasswordResetEmail(Account account, String verificationCode) {
    String emailContent = String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body {
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        margin: 0;
                        padding: 0;
                        background-color: #f5f5f5;
                    }
                    .email-container {
                        max-width: 600px;
                        margin: 20px auto;
                        border-radius: 10px;
                        overflow: hidden;
                        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
                    }
                    .header {
                        background-color: #d32f2f;
                        color: white;
                        padding: 25px;
                        text-align: center;
                    }
                    .header h2 {
                        margin: 0;
                        font-size: 24px;
                        font-weight: 600;
                    }
                    .content {
                        padding: 30px;
                        background-color: white;
                    }
                    .content h3 {
                        color: #d32f2f;
                        margin-top: 0;
                        font-size: 20px;
                    }
                    .content p {
                        margin-bottom: 15px;
                        font-size: 16px;
                    }
                    .verification-code {
                        font-size: 28px;
                        font-weight: bold;
                        letter-spacing: 4px;
                        text-align: center;
                        margin: 20px 0;
                        padding: 20px;
                        background-color: #ffebee;
                        border-radius: 8px;
                        border: 2px dashed #d32f2f;
                        color: #d32f2f;
                    }
                    .footer {
                        padding: 20px;
                        background-color: #f5f5f5;
                        text-align: center;
                        font-size: 12px;
                        color: #777;
                        border-top: 1px solid #e0e0e0;
                    }
                    .highlight-box {
                        background-color: #fff3e0;
                        border-left: 4px solid #ff9800;
                        padding: 15px;
                        margin: 20px 0;
                        border-radius: 0 4px 4px 0;
                    }
                    .security-box {
                        background-color: #ffebee;
                        border-left: 4px solid #d32f2f;
                        padding: 15px;
                        margin: 20px 0;
                        border-radius: 0 4px 4px 0;
                    }
                </style>
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <h2>🔐 LMS Platform - Password Reset</h2>
                    </div>
                    <div class="content">
                        <h3>Password Reset Verification Code</h3>
                        <p>Hello,</p>
                        <p>We received a request to reset your password for your LMS Platform account (<strong>%s</strong>).</p>
                        
                        <div class="verification-code">%s</div>
                        
                        <div class="security-box">
                            <p><strong>⚠️ Security Notice:</strong></p>
                                                         <ul>
                                 <li>This code will expire in <strong>1 minutes</strong></li>
                                 <li>Do not share this code with anyone</li>
                                 <li>If you didn't request this reset, please ignore this email</li>
                                 <li>For security, this code can only be used once</li>
                             </ul>
                        </div>
                        
                        <div class="highlight-box">
                            <p><strong>💡 Need Help?</strong></p>
                            <p>If you're having trouble, please contact our support team.</p>
                        </div>
                        
                        <p>Best regards,<br><strong>The LMS Platform Team</strong></p>
                    </div>
                    <div class="footer">
                        <p>© 2025 LMS Platform. All rights reserved.</p>
                        <p>This is an automated message, please do not reply directly to this email.</p>
                        <p>For security reasons, this email was sent to %s</p>
                    </div>
                </div>
            </body>
            </html>
            """,
            account.getEmail(),
            verificationCode,
            account.getEmail());

    emailSender.sendHtmlEmail(
            account.getEmail(),
            "🔐 LMS Platform - Password Reset Verification Code",
            emailContent);
}

/**
 * Enhanced verification code validation with proper email linking
 * @param email The user's email address
 * @param code The verification code
 * @return true if code is valid, throws exception otherwise
 */
public boolean verifyResetCode(String email, String code) {
    // Validate inputs
    if (email == null || email.trim().isEmpty()) {
        throw new IllegalArgumentException("Email is required");
    }
    if (code == null || code.trim().isEmpty()) {
        throw new IllegalArgumentException("Verification code is required");
    }

    // Find account by email
    Account account = accountRepository.findByEmail(email.trim().toLowerCase())
            .orElseThrow(() -> new RuntimeException("Account not found with email: " + email));

    // Check if account is active
    if (!"Active".equals(account.getStatus())) {
        throw new RuntimeException("Account is not active. Please contact support.");
    }

    // Find verification token by code and account (ensures code belongs to this user)
    VerificationToken verificationToken = verificationTokenRepository.findByTokenAndAccount(code.trim(), account)
            .orElseThrow(() -> new RuntimeException("Invalid verification code"));

    // Check if token has expired
    if (verificationToken.getExpiryDate().before(new java.util.Date())) {
        // Clean up expired token
        verificationTokenRepository.delete(verificationToken);
        throw new RuntimeException("Verification code has expired. Please request a new one.");
    }

    // Code is valid and not expired
    return true;
}

/**
 * Enhanced password reset with verification code and proper security measures
 * @param email The user's email address
 * @param verificationCode The verification code
 * @param newPassword The new password
 */
public void resetPasswordWithVerification(String email, String verificationCode, String newPassword) {
    // Validate inputs
    if (email == null || email.trim().isEmpty()) {
        throw new IllegalArgumentException("Email is required");
    }
    if (verificationCode == null || verificationCode.trim().isEmpty()) {
        throw new IllegalArgumentException("Verification code is required");
    }
    if (newPassword == null || newPassword.trim().isEmpty()) {
        throw new IllegalArgumentException("New password is required");
    }

    // Find account by email
    Account account = accountRepository.findByEmail(email.trim().toLowerCase())
            .orElseThrow(() -> new RuntimeException("Account not found with email: " + email));

    // Check if account is active
    if (!"Active".equals(account.getStatus())) {
        throw new RuntimeException("Account is not active. Please contact support.");
    }

    // Find and validate verification token
    VerificationToken verificationToken = verificationTokenRepository.findByTokenAndAccount(verificationCode.trim(), account)
            .orElseThrow(() -> new RuntimeException("Invalid verification code"));

    // Check if token has expired
    if (verificationToken.getExpiryDate().before(new java.util.Date())) {
        // Clean up expired token
        verificationTokenRepository.delete(verificationToken);
        throw new RuntimeException("Verification code has expired. Please request a new one.");
    }

    // Validate new password strength
    validatePasswordStrength(newPassword);

    // Update password
    account.setPassword(passwordEncoder.encode(newPassword.trim()));
    account.setLastReset(Timestamp.valueOf(LocalDateTime.now()));
    accountRepository.save(account);

    // Delete the verification code after successful reset
    verificationTokenRepository.delete(verificationToken);
    
    // Send confirmation email
    sendPasswordChangeConfirmation(account);
}

private void sendPasswordChangeConfirmation(Account account) {
    String emailContent = String.format("""
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>
                body {
                    font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                    line-height: 1.6;
                    color: #333;
                    margin: 0;
                    padding: 0;
                    background-color: #f5f5f5;
                }
                .email-container {
                    max-width: 600px;
                    margin: 20px auto;
                    border-radius: 10px;
                    overflow: hidden;
                    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
                }
                .header {
                    background-color: #d32f2f;
                    color: white;
                    padding: 25px;
                    text-align: center;
                }
                .header h2 {
                    margin: 0;
                    font-size: 24px;
                    font-weight: 600;
                }
                .content {
                    padding: 30px;
                    background-color: white;
                }
                .content h3 {
                    color: #d32f2f;
                    margin-top: 0;
                    font-size: 20px;
                }
                .content p {
                    margin-bottom: 15px;
                    font-size: 16px;
                }
                .footer {
                    padding: 20px;
                    background-color: #f5f5f5;
                    text-align: center;
                    font-size: 12px;
                    color: #777;
                    border-top: 1px solid #e0e0e0;
                }
                .highlight-box {
                    background-color: #ffebee;
                    border-left: 4px solid #d32f2f;
                    padding: 15px;
                    margin: 20px 0;
                    border-radius: 0 4px 4px 0;
                }
            </style>
        </head>
        <body>
            <div class="email-container">
                <div class="header">
                    <h2>LMS Team Platform - Password Changed</h2>
                </div>
                <div class="content">
                    <h3>Password Changed Successfully</h3>
                    <p>Hello %s,</p>
                    <p>Your password for account ID: %d has been successfully changed.</p>
                    <div class="highlight-box">
                        <p><strong>Security Notice:</strong> If you didn't make this change, please contact support immediately.</p>
                    </div>
                    <p>Date of change: %s</p>
                    <p>Best regards,</p>
                    <p><strong>The LMS Team</strong></p>
                </div>
                <div class="footer">
                    <p>© 2025 LMS Team Platform. All rights reserved.</p>
                    <p>This is an automated message, please do not reply directly to this email.</p>
                </div>
            </div>
        </body>
        </html>
        """,
            account.getEmail(),
        account.getAccountId(),
        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
    );

    emailSender.sendHtmlEmail(
        account.getEmail(),
        "Password Changed for Account ID: " + account.getAccountId(),
        emailContent
    );
}
    public Optional<Map<String, Object>> login(String email, String password) {
        return accountRepository.findByEmail(email)
                .filter(account -> "active".equalsIgnoreCase(account.getStatus()))
                .filter(account -> passwordEncoder.matches(password, account.getPassword()))
                .flatMap(account -> {
                    // Fetch User separately (assuming you have userRepository)
                    Optional<User> userOpt = userRepository.findByAccountId(account.getAccountId());

                    return userOpt.map(user -> {
                        Map<String, Object> result = new HashMap<>();
                        result.put("accountId", account.getAccountId());
                        result.put("email", account.getEmail());
                        result.put("userId", user.getUserId());
                        result.put("role", user.getRole());
                        return result;
                    });
                });
    }

    private String getFullName(User user) {
        return user.getFirstName() +
                (user.getMiddleName() != null ? " " + user.getMiddleName() : "") +
                " " + user.getLastName();
    }
    public Long getCountOfAccounts() {
        return accountRepository.count();
    }
    public Optional<Account> findByEmail(String email){
        return accountRepository.findByEmail(email);
    }
    public Optional<Account> findByUserId(Integer id){return accountRepository.findByUserId(id);}
    /**
     * Changes password directly without requiring tokens or verification codes
     * @param email The user's email address (for identification)
     * @param currentPassword The user's current password (for verification)
     * @param newPassword The new password to set
     */
    public void changePassword(String email, String currentPassword, String newPassword) {
        // Validate inputs
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (currentPassword == null || currentPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Current password is required");
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("New password is required");
        }

        // Find account by email
        Account account = accountRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Account not found with email: " + email));

        // Check if account is active
        if (!"Active".equalsIgnoreCase(account.getStatus())) {
            throw new RuntimeException("Account is not active. Please contact support.");
        }

        // Verify current password matches
        if (!passwordEncoder.matches(currentPassword, account.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        // Validate new password strength
        validatePasswordStrength(newPassword);

        // Check if new password is different from current
        if (passwordEncoder.matches(newPassword, account.getPassword())) {
            throw new IllegalArgumentException("New password must be different from current password");
        }

        // Update password
        account.setPassword(passwordEncoder.encode(newPassword.trim()));
        account.setLastReset(Timestamp.valueOf(LocalDateTime.now()));
        accountRepository.save(account);

        // Send confirmation email
        sendPasswordChangeConfirmation(account);
    }
}
