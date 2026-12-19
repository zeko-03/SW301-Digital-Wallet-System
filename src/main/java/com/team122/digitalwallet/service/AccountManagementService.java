package com.team122.digitalwallet.service;

import com.team122.digitalwallet.model.User;
import com.team122.digitalwallet.repository.UserRepository;

import java.sql.SQLException;

public class AccountManagementService {

    private final UserRepository userRepository;

    public AccountManagementService() {
        this.userRepository = new UserRepository();
    }

    public boolean suspendAccount(int userId) {
        try {
            return userRepository.updateAccountStatus(userId, "SUSPENDED");
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean closeAccount(int userId) {
        try {
            return userRepository.updateAccountStatus(userId, "CLOSED");
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean reactivateAccount(int userId) {
        try {
            User user = userRepository.findById(userId);

            if (user == null
                    || !"APPROVED".equals(user.getVerificationStatus())) {
                return false;
            }

            return userRepository.updateAccountStatus(userId, "ACTIVE");
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isAccountActive(int userId) {
        try {
            User user = userRepository.findById(userId);

            return user != null
                    && "ACTIVE".equals(user.getAccountStatus());
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}