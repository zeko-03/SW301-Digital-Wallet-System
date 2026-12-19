package com.team122.digitalwallet.service;

import com.team122.digitalwallet.model.User;
import com.team122.digitalwallet.repository.UserRepository;

import java.sql.SQLException;

public class ProfileService {

    private final UserRepository userRepository;

    public ProfileService() {
        this.userRepository = new UserRepository();
    }

    public User getProfile(int userId) {
        try {
            return userRepository.findById(userId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean updateProfile(
            int userId,
            String fullName,
            String email,
            String phoneNumber) {

        if (fullName == null || fullName.isBlank()
                || email == null || email.isBlank()
                || phoneNumber == null || phoneNumber.isBlank()) {
            return false;
        }

        try {
            return userRepository.updateProfile(
                    userId,
                    fullName.trim(),
                    email.trim(),
                    phoneNumber.trim()
            );
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean changePassword(
            int userId,
            String currentPassword,
            String newPassword) {

        if (currentPassword == null || currentPassword.isBlank()
                || newPassword == null || newPassword.isBlank()) {
            return false;
        }

        try {
            User user = userRepository.findById(userId);

            if (user == null || user.getPasswordHash() == null) {
                return false;
            }

            if (!PasswordUtil.verifyPassword(
                    currentPassword,
                    user.getPasswordHash())) {
                return false;
            }

            if (currentPassword.equals(newPassword)) {
                return false;
            }

            String newPasswordHash =
                    PasswordUtil.hashPassword(newPassword);

            return userRepository.updatePassword(
                    userId,
                    newPasswordHash
            );

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}