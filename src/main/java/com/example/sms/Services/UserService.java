package com.example.sms.Services;

import com.example.sms.Models.Account;
import com.example.sms.Models.User;
import com.example.sms.Repositories.AccountRepository;
import com.example.sms.Repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public User getUserByIdOrThrow(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
    }

    public List<User> getUsersByGrade(Integer gradeId) {
        return userRepository.findUsersByGrade(gradeId);
    }

    @Transactional
    public User createUser(User userRequest) {
        // First create the user without account
        User user = new User();
        user.setRole(userRequest.getRole());
        user.setFirstName(userRequest.getFirstName());
        user.setMiddleName(userRequest.getMiddleName());
        user.setLastName(userRequest.getLastName());
        user.setGender(userRequest.getGender());
        user.setAddress(userRequest.getAddress());
        user.setBirthDate(userRequest.getBirthDate());
        user.setPhoneNumber(userRequest.getPhoneNumber());
        user.setPhoto(userRequest.getPhoto());
        user.setNationalId(userRequest.getNationalId());
        user.setIsDeleted(userRequest.getIsDeleted() != null ? userRequest.getIsDeleted() : false);
        user.setJoinedOn(userRequest.getJoinedOn() != null ? userRequest.getJoinedOn() : new Date(System.currentTimeMillis()));
        user.setLeftOn(userRequest.getLeftOn());
        user.setAccount(userRequest.getAccount());
        // Save user first to generate the user ID
        User savedUser = userRepository.save(user);

        // If account details were provided in the request, create the account
        if (userRequest.getAccount() != null) {
            Account accountRequest = userRequest.getAccount();
            Account account = new Account();
            account.setEmail(accountRequest.getEmail());
            account.setPassword(passwordEncoder.encode(accountRequest.getPassword()));
            account.setStatus("Active");
            account.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));

            // Save the account
            Account savedAccount = accountRepository.save(account);

            // Update the user with the account reference
            savedUser.setAccount(savedAccount);
            return userRepository.save(savedUser);
        }

        return savedUser;
    }
    public List<User> getAllUsers() {
        return userRepository.findByIsDeleted(false);
    }

    public List<User> getUsersByRoleId(Integer roleId) {
        return userRepository.findByRoleId(roleId);
    }

    public List<Map<String, Long>> countOfGrades(){
        return userRepository.getGradeCounts();
    }

    public Long getCountOfUsers() {
        return userRepository.count();
    }

    public Long getCountOfStudents() {
        return userRepository.countOfStudents();
    }

    public Long getCountOfTeachers() {
        return userRepository.countOfTeachers();
    }

    public List<Map<String, Long>> countUsersByGrade() {
        return userRepository.getGradeCounts();
    }

    public int deleteUser(int id) {
        return userRepository.deleteUser(id);
    }

    @Transactional
    public boolean updateUser(Integer id, User updatedUser) {
        Optional<User> existingUserOpt = userRepository.findById(id);
        if (existingUserOpt.isPresent()) {
            User user = existingUserOpt.get();

            // Update user basic information
            user.setRole(updatedUser.getRole());
            user.setFirstName(updatedUser.getFirstName());
            user.setMiddleName(updatedUser.getMiddleName());
            user.setLastName(updatedUser.getLastName());
            user.setGender(updatedUser.getGender());
            user.setAddress(updatedUser.getAddress());
            user.setBirthDate(updatedUser.getBirthDate());
            user.setPhoneNumber(updatedUser.getPhoneNumber());
            user.setPhoto(updatedUser.getPhoto());
            user.setNationalId(updatedUser.getNationalId());
            user.setIsDeleted(updatedUser.getIsDeleted());
            user.setJoinedOn(updatedUser.getJoinedOn());
            user.setLeftOn(updatedUser.getLeftOn());

            // Handle account update/creation properly
            if (updatedUser.getAccount() != null) {
                Account accountRequest = updatedUser.getAccount();
                
                if (user.getAccount() != null) {
                    // Update existing account
                    Account existingAccount = user.getAccount();
                    existingAccount.setEmail(accountRequest.getEmail());
                    
                    // Only update password if it's provided (not null/empty)
                    if (accountRequest.getPassword() != null && !accountRequest.getPassword().trim().isEmpty()) {
                        existingAccount.setPassword(passwordEncoder.encode(accountRequest.getPassword()));
                    }
                    
                    // Save the updated account
                    accountRepository.save(existingAccount);
                } else {
                    // Create new account if user doesn't have one
                    Account newAccount = new Account();
                    newAccount.setEmail(accountRequest.getEmail());
                    newAccount.setPassword(passwordEncoder.encode(accountRequest.getPassword()));
                    newAccount.setStatus("Active");
                    newAccount.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
                    
                    // Save the new account first
                    Account savedAccount = accountRepository.save(newAccount);
                    
                    // Then associate it with the user
                    user.setAccount(savedAccount);
                }
            }
            
            // Save the updated user
            userRepository.save(user);
            return true;
        }
        return false;
    }

    public List<User> getUsersWithoutAccounts() {
        return userRepository.findUsersWithNoAccounts();
    }

    public List<User> getNonStudent() {
        return userRepository.findNonStudents();
    }

    public List<User> getNonTeachers() {
        return userRepository.findNonTeachers();
    }
    public Optional<User> getByAccountId(Integer id){return userRepository.findByAccountId(id);}
    public Integer findTeacherIdByUserId(Integer id){
        return userRepository.findTeacherIdByUserId(id);
    }
}
