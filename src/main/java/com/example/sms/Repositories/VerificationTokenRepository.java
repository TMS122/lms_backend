package com.example.sms.Repositories;

import com.example.sms.Models.Account;
import com.example.sms.Models.VerificationToken;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    VerificationToken findByToken(String token);
    Optional<VerificationToken> findByTokenAndAccount(String token, Account account);
    
    // Find all tokens for an account (for rate limiting check)
    List<VerificationToken> findByAccount(Account account);
    
    // Find expired tokens for an account
    @Query("SELECT vt FROM VerificationToken vt WHERE vt.account = :account AND vt.expiryDate < CURRENT_TIMESTAMP")
    List<VerificationToken> findExpiredTokensByAccount(@Param("account") Account account);
}