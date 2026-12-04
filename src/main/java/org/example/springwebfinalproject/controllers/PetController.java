package org.example.springwebfinalproject.controllers;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.example.springwebfinalproject.pet.Pet;
import org.example.springwebfinalproject.pet.PetConverter;
import org.example.springwebfinalproject.pet.PetDto;
import org.example.springwebfinalproject.pet.PetService;


@RestController
@RequestMapping("/pets")
public class PetController {

    private final PetService petService;
    private final PetConverter petConverter;
    private final Logger log = LoggerFactory.getLogger(PetController.class);

    public PetController(PetService petService, PetConverter petConverter) {
        this.petService = petService;
        this.petConverter = petConverter;
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetDto> getPet(@PathVariable Long id) {
        log.info("Getting pet with id={}", id);
        Pet pet = petService.getPetById(id);
        return ResponseEntity.ok(petConverter.toDto(pet));
    }

    @PostMapping
    public ResponseEntity<PetDto> createPet(@Valid @RequestBody PetDto petDto) {
        log.info("Creating pet={}", petDto.name());
        Pet createdPet = petService.createPet(petConverter.toModel(petDto));
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(petConverter.toDto(createdPet));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(@PathVariable Long id) {
        log.info("Deleting pet id={}", id);
        petService.deletePet(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<PetDto> updatePet(
            @PathVariable Long id,
            @Valid @RequestBody PetDto petDto) {
        log.info("Updating pet id={}", id);
        Pet updatedPet = petService.updatePet(id, petDto.name());
        return ResponseEntity.ok(petConverter.toDto(updatedPet));
    }
}
