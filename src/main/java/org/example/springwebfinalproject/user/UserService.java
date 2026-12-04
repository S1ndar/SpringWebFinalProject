package org.example.springwebfinalproject.user;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.example.springwebfinalproject.pet.PetRepository;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PetRepository petRepository;
    private final AtomicLong counter = new AtomicLong(1);
    private final Logger log = LoggerFactory.getLogger(UserService.class);

    public UserService(UserRepository userRepository, PetRepository petRepository) {
        this.userRepository = userRepository;
        this.petRepository = petRepository;
    }

    public User createUser(User user){
        log.info("Creating user {}", user);
        Long id = counter.getAndIncrement();
        user.setId(id);
        userRepository.addUser(user);
        return user;

    }
    public User getUserById(Long id) {
        return userRepository.getUserById(id);
    }

    public User updateUser(Long id, User updatedData) {
        log.info("Updating user id={}", id);
        User userToUpdate = getUserById(id);
        userToUpdate.setName(updatedData.getName());
        userToUpdate.setEmail(updatedData.getEmail());
        userToUpdate.setAge(updatedData.getAge());
        return userToUpdate;
    }

    public void deleteUser(Long id) {
        log.info("Deleting user id={}", id);
        User user = getUserById(id);
        user.getPets().forEach(pet -> petRepository.removePet(pet.getId()));
        userRepository.removeUser(id);
    }

    public void resetForTests() {
        userRepository.clear();
        counter.set(1);
    }
}
