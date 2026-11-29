package model;

import java.util.UUID;

public record User(UUID id, String username, String password, Role role) {

    public static User create(String username, String password, Role role) {
        return new User(UUID.randomUUID(), username, password, role);
    }
}
