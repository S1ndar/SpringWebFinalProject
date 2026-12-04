package org.example.springwebfinalproject.pet;

import org.example.springwebfinalproject.Exceptions.PetNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class PetRepository {
    private final Map<Long, Pet> pets = new ConcurrentHashMap<>();
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    public void addPet(Pet newPet) {
        log.info("Adding pet ({})", newPet.getId());
        pets.put(newPet.getId(), newPet);
    }

    public Pet getPetById(Long petId) {
        log.info("Getting pet ({})", petId);
        return Optional.ofNullable(pets.get(petId))
                .orElseThrow(() -> new PetNotFoundException(petId));
    }

    public void removePet(Long petId) {
        log.info("Removing pet ({})", petId);
        if (pets.remove(petId) == null) {
            throw new PetNotFoundException(petId);
        }
    }

    public void clear() {
        pets.clear();
    }
}
