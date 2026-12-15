package service;

import model.ModelUtil;
import model.User;
import model.Role;
import repository.CsvTable;
import service.exception.AuthException;

import java.io.IOException;
import java.util.*;

public class AuthService {

    private final CsvTable usersTable;
    private User currentUser;

    // Constructor
    public AuthService(CsvTable usersTable) {
        this.usersTable = usersTable;
        currentUser = null;
    }

    public User updateProfile(String userId, String newFullName, String newUsername, String newPassword) {
        String trimmedName = newFullName == null ? "" : newFullName.trim();
        String trimmedUsername = newUsername == null ? "" : newUsername.trim();

        if (trimmedName.isEmpty()) {
            throw new AuthException("Full name cannot be empty.");
        }
        if (trimmedUsername.isEmpty()) {
            throw new AuthException("Username cannot be empty.");
        }

        Map<String, String> existingRecord = usersTable.getRecord(userId);
        if (existingRecord == null) {
            throw new AuthException("User '%s' was not found.".formatted(userId));
        }

        // Prevent colliding with another user's username
        boolean usernameTaken = usersTable.find((
                row -> trimmedUsername.equalsIgnoreCase(row.get("username")) && !userId.equals(row.get("id"))
        )).stream().findAny().isPresent();

        if (usernameTaken) {
            throw new AuthException("Username '%s' is already in use.".formatted(trimmedUsername));
        }

        Map<String, String> updatedRecord = new HashMap<>(existingRecord);
        updatedRecord.put("fullName", trimmedName);
        updatedRecord.put("username", trimmedUsername);

        if (newPassword != null && !newPassword.isBlank()) {
            updatedRecord.put("password", newPassword);
        }

        usersTable.updateRecord(userId, updatedRecord);
        try {
            usersTable.save();
        } catch (IOException e) {
            throw new AuthException("Unable to save 'users' table.", e);
        }

        User updatedUser = ModelUtil.mapToUser(updatedRecord);
        if (currentUser != null && userId.equals(currentUser.id())) {
            currentUser = updatedUser;
        }

        return updatedUser;
    }

    public User login(String username, String password) {

        if (username == null || username.isBlank()) {
            throw new AuthException("Username is required.");
        }

        if (password == null || password.isBlank()) {
            throw new AuthException("Password is required.");
        }

        // Search for username
        List<Map<String, String>> foundUsers = usersTable.find(row -> username.equals(row.get("username")));

        // User does not exist
        if (foundUsers.isEmpty()) {
            currentUser = null;
            throw new AuthException("Incorrect username '%s'.".formatted(username));
        }

        Map<String, String> foundUser = foundUsers.getFirst();

        // Check password
        if (!foundUser.get("password").equals(password)) {
            currentUser = null;
            throw new AuthException("Incorrect password '%s'.".formatted(password));
        }

        // Convert Map to User
        User user = new User(
                foundUser.get("id"),
                foundUser.get("fullName"),
                foundUser.get("username"),
                foundUser.get("password"),
                Role.valueOf(foundUser.get("role"))
        );

        currentUser = user;
        return user;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean hasRole(Role role) {
        return currentUser != null && currentUser.role() == role;
    }
}