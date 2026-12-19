
package com.team122.digitalwallet.service;

import com.team122.digitalwallet.model.Admin;
import com.team122.digitalwallet.model.User;
import com.team122.digitalwallet.repository.AdminRepository;
import com.team122.digitalwallet.repository.UserRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuthService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;

    private Integer currentUserId;
    private Integer currentAdminId;

    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 15;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public AuthService() {
        this.userRepository = new UserRepository();
        this.adminRepository = new AdminRepository();
    }

    public Integer getCurrentUserId() {
        return currentUserId;
    }

    public Integer getCurrentAdminId() {
        return currentAdminId;
    }

    public User loginUser(String email, String password) throws SQLException {
        User user = userRepository.findByEmail(email);

        if (user == null) {
            return null;
        }

        if (isLocked(user.getLockedUntil())) {
            return null;
        }

        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            int attempts = user.getFailedLoginAttempts() + 1;

            userRepository.updateFailedLoginAttempts(user.getUserId(), attempts);

            if (attempts >= MAX_LOGIN_ATTEMPTS) {
                String lockedUntil = LocalDateTime.now()
                        .plusMinutes(LOCK_DURATION_MINUTES)
                        .format(FORMATTER);

                userRepository.updateLockedUntil(user.getUserId(), lockedUntil);
            }

            return null;
        }

        String accountStatus = user.getAccountStatus();

        if (!"ACTIVE".equals(accountStatus)
                && !"PENDING_VERIFICATION".equals(accountStatus)) {
            return null;
        }

        userRepository.updateFailedLoginAttempts(user.getUserId(), 0);
        userRepository.updateLockedUntil(user.getUserId(), null);

        currentUserId = user.getUserId();
        currentAdminId = null;

        return user;
    }

    public Admin loginAdmin(String email, String password) throws SQLException {
        Admin admin = adminRepository.findByEmail(email);

        if (admin == null) {
            return null;
        }

        if (isLocked(admin.getLockedUntil())) {
            return null;
        }

        if (!PasswordUtil.verifyPassword(password, admin.getPasswordHash())) {
            int attempts = admin.getFailedLoginAttempts() + 1;

            adminRepository.updateFailedLoginAttempts(admin.getAdminId(), attempts);

            if (attempts >= MAX_LOGIN_ATTEMPTS) {
                String lockedUntil = LocalDateTime.now()
                        .plusMinutes(LOCK_DURATION_MINUTES)
                        .format(FORMATTER);

                adminRepository.updateLockedUntil(admin.getAdminId(), lockedUntil);
            }

            return null;
        }

        adminRepository.updateFailedLoginAttempts(admin.getAdminId(), 0);
        adminRepository.updateLockedUntil(admin.getAdminId(), null);

        currentAdminId = admin.getAdminId();
        currentUserId = null;

        return admin;
    }

    public void logout() {
        currentUserId = null;
        currentAdminId = null;
    }

    private boolean isLocked(String lockedUntil) {
        if (lockedUntil == null || lockedUntil.isBlank()) {
            return false;
        }

        try {
            LocalDateTime lockTime = LocalDateTime.parse(lockedUntil, FORMATTER);
            return LocalDateTime.now().isBefore(lockTime);
        } catch (Exception e) {
            return false;
        }
    }
}
