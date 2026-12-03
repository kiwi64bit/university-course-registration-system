package service;

import model.User;
import model.Role;
import repository.CsvTable;
import repository.exception.*;

import java.io.IOException;
import java.util.*;

public class AuthService {

    private final CsvTable userTable;
    private User currentUser;

    // Constructor
    public AuthService() throws IOException {

        userTable = CsvTable.open("users");

        currentUser = null;
    }

    // Register
    public User register(String username, String password, Role role)
            throws IOException {

        if (username == null || username.isBlank()) {
            throw new InvalidUsernameException();
        }

        if (password == null || password.isBlank()) {
            throw new InvalidPasswordException();
        }

        if (role == null) {
            throw new InvalidRoleException();
        }

        // Check if username already exists
        for (Map<String, String> record : userTable.getRecords()) {

            if (record.get("username").equals(username)) {
                throw new UsernameAlreadyExistsException(username);
            }
        }

        // Create new user
        User user = User.create(username, password, role);

        // Convert User to Map
        Map<String, String> record = new HashMap<>();

        record.put("id", user.id().toString());
        record.put("username", user.username());
        record.put("password", user.password());
        record.put("role", user.role().name());

        // Add user to CSV
        userTable.addRecord(record);

        userTable.save();

        return user;
    }

    // Login
    public Optional<User> login(String username, String password) {

        if (username == null || username.isBlank()) {
            throw new InvalidUsernameException();
        }

        if (password == null || password.isBlank()) {
    throw new InvalidPasswordException("Password is required.");
}

        // Search for username
        Map<String, String> foundUser = null;

        for (Map<String, String> record : userTable.getRecords()) {

            if (record.get("username").equals(username)) {
                foundUser = record;
                break;
            }
        }

        // User does not exist
        if (foundUser == null) {

            currentUser = null;

            throw new UserNotFoundException(username);
        }

        // Check password
        if (!foundUser.get("password").equals(password)) {

            currentUser = null;

            throw new InvalidPasswordException();
        }

        // Convert Map to User
        User user = new User(
                UUID.fromString(foundUser.get("id")),
                foundUser.get("username"),
                foundUser.get("password"),
                Role.valueOf(foundUser.get("role"))
        );

        currentUser = user;

        return Optional.of(user);
    }

    // Logout
    public void logout() {
        currentUser = null;
    }

    // Get Current User
    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    // Check if user is logged in
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    // Check Role
    public boolean hasRole(Role role) {
        return currentUser != null && currentUser.role() == role;
    }
}