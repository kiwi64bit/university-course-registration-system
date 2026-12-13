package model;

import java.util.UUID;

public record User(String id, String username, String password, Role role) {
}
