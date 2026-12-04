package org.example.springwebfinalproject.Exceptions;

public class UserNotFoundException extends ResourceNotFoundException {
    public UserNotFoundException(Long id) {
        super("User not found", "User with id=%s not found".formatted(id));
    }
}