package org.example.springwebfinalproject.user;

import org.example.springwebfinalproject.Exceptions.UserNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class UserRepository {
    private final Map<Long, User> users =  new HashMap<>();
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    public User getUserById(Long id){
        log.info("Getting user ({})", id);
        return Optional.ofNullable(users.get(id))
                .orElseThrow(()->new UserNotFoundException(id));
    }

    public void addUser(User user){
        users.put(user.getId(),user);
    }

    public void removeUser(Long id){
        log.info("Removing user ({})", id);
        if (users.remove(id) == null){
            throw new UserNotFoundException(id);
        }
    }

    public void clear() {
        users.clear();
    }
}
