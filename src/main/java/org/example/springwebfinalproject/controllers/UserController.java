package org.example.springwebfinalproject.controllers;


import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;

import org.example.springwebfinalproject.user.User;
import org.example.springwebfinalproject.user.UserConverter;
import org.example.springwebfinalproject.user.UserDto;
import org.example.springwebfinalproject.user.UserService;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final UserConverter userConverter;
    private final Logger log = LoggerFactory.getLogger(UserController.class);

    public UserController(UserService userService, UserConverter userConverter) {
        this.userService = userService;
        this.userConverter = userConverter;
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        log.info("Getting user by id={}", id);
        User user = userService.getUserById(id);
        return ResponseEntity.ok(userConverter.toDto(user));
    }

    @PostMapping
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserDto userDto) {
        log.info("Creating user={}", userDto.name());
        User createdUser = userService.createUser(userConverter.toModel(userDto));
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userConverter.toDto(createdUser));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserById(@PathVariable Long id) {
        log.info("Deleting user by id={}", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserDto userDto) {
        log.info("Updating user by id={}", id);
        User updatedUser = userService.updateUser(id, userConverter.toModel(userDto));
        return ResponseEntity.ok(userConverter.toDto(updatedUser));
    }
}
