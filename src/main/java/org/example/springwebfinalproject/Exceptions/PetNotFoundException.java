package org.example.springwebfinalproject.Exceptions;

public class PetNotFoundException extends ResourceNotFoundException {
    public PetNotFoundException(Long id) {
        super("Pet not found", "Pet with id=%s not found".formatted(id));
    }
}
