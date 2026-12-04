package org.example.springwebfinalproject.pet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.example.springwebfinalproject.user.User;
import org.example.springwebfinalproject.user.UserRepository;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class PetService {

    private final AtomicLong counter = new AtomicLong(1);
    private final UserRepository userRepository;
    private final PetRepository petRepository;
    private final Logger log = LoggerFactory.getLogger(PetService.class);

    public PetService(PetRepository petRepository, UserRepository userRepository) {
        this.petRepository = petRepository;
        this.userRepository = userRepository;
    }

    public Pet createPet(Pet newPet) {
        log.info("Creating a new pet {}", newPet.getName());
        if (newPet.getUserId() == null) {
            throw new IllegalArgumentException("User ID must not be null when creating a pet");
        }
        User owner = userRepository.getUserById(newPet.getUserId());

        Long id = counter.getAndIncrement();
        newPet.setId(id);
        petRepository.addPet(newPet);
        owner.getPets().add(newPet);
        return newPet;
    }


    public Pet getPetById(Long petId) {
        return petRepository.getPetById(petId);
    }

    public Pet updatePet(Long petId, String name) {
        log.info("Updating pet ({}, {})", petId, name);
        Pet petToUpdate = petRepository.getPetById(petId);
        petToUpdate.setName(name);
        return petToUpdate;
    }

    public void deletePet(Long petId) {
        log.info("Deleting pet ({})", petId);
        Pet petToDelete = petRepository.getPetById(petId);
        User owner = userRepository.getUserById(petToDelete.getUserId());
        owner.getPets().removeIf(p -> Objects.equals(p.getId(), petId));
        petRepository.removePet(petId);
    }

    public void resetForTests() {
        petRepository.clear();
        counter.set(1);
    }
}
