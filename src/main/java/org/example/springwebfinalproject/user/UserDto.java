package org.example.springwebfinalproject.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import org.example.springwebfinalproject.pet.PetDto;

import java.util.List;

public record UserDto(
        @Null(message = "ID must not be provided by client")
        Long id,

        @NotBlank(message = "Name must not be blank")
        @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
        String name,

        @NotBlank(message = "Email must not be blank")
        @Email(message = "Email must be a valid email address")
        String email,

        @NotNull(message = "Age must not be null")
        @Min(value = 0, message = "Age must be at least 0")
        @Max(value = 150, message = "Age must not exceed 150")
        Integer age,

        @Null(message = "Pets list cannot be modified directly")
        List<PetDto> pets
) {}

