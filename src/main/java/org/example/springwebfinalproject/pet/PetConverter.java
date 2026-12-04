package org.example.springwebfinalproject.pet;


import org.springframework.stereotype.Component;

@Component
public class PetConverter {

    public Pet toModel(PetDto dto) {
        return new Pet(dto.id(), dto.name(), dto.userId());
    }

    public PetDto toDto(Pet pet) {
        return new PetDto(pet.getId(), pet.getName(), pet.getUserId());
    }
}

