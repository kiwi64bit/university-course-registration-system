package model;

import java.util.UUID;

public record User(String id, String fullName, String username, String password, Role role) {
}
