package org.example.springwebfinalproject.pet;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PetDto(
        @Null(message = "ID must not be provided by client")
        Long id,

        @NotBlank(message = "Pet name must not be blank")
        @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
        String name,

        @Positive(message = "User ID must be positive")
        Long userId
) {}

