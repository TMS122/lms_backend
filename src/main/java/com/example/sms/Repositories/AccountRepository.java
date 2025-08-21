package com.example.sms.Repositories;

import com.example.sms.Models.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Integer> {

    // Basic email search without user relationship
    @Query("SELECT a FROM Account a WHERE a.email = :email AND lower(a.status) = 'active'")
    Optional<Account> findActiveAccountByEmail(@Param("email") String email);

    // Simple email search
    Optional<Account> findByEmail(String email);

    // Can't implement findByUserId directly here - should be in UserRepository
     @Query(value="""
     SELECT a.* FROM accounts a
     JOIN users u on u.account_id = a.account_id
     WHERE u.user_id = :userId""", nativeQuery = true)
     Optional<Account> findByUserId(@Param("userId") Integer userId);

    @Modifying
    @Transactional
    @Query("""
        UPDATE Account a
        SET a.password = :password, 
            a.lastReset = CURRENT_TIMESTAMP
        WHERE a.accountId = :accountId
        """)
    int changePassword(
            @Param("accountId") Integer accountId,
            @Param("password") String password);

    // Can't implement this without Account->User reference
    // @Query("SELECT a FROM Account a JOIN a.user u WHERE u.nationalId = :nationalId")
    // Optional<Account> findByUserNationalId(@Param("nationalId") String nationalId);

    // Email existence check
    boolean existsByEmail(String email);

    // Can't implement this without Account->User reference
    // @Query("SELECT a FROM Account a LEFT JOIN FETCH a.user WHERE a.email = :email")
    // Optional<Account> findByEmailWithUser(@Param("email") String email);
}