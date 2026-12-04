package org.example.springwebfinalproject.user;

import org.springframework.stereotype.Component;
import org.example.springwebfinalproject.pet.PetConverter;
import org.example.springwebfinalproject.pet.PetDto;

import java.util.List;

@Component
public class UserConverter {

    private final PetConverter petConverter;

    public UserConverter(PetConverter petConverter) {
        this.petConverter = petConverter;
    }

    public User toModel(UserDto dto) {
        return new User(dto.id(), dto.name(), dto.email(), dto.age());
    }

    public UserDto toDto(User user) {
        List<PetDto> petDtos = user.getPets().stream()
                .map(petConverter::toDto)
                .toList();
        return new UserDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge(),
                petDtos
        );
    }
}
