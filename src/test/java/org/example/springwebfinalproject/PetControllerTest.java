package org.example.springwebfinalproject;

import org.example.springwebfinalproject.pet.PetService;
import org.example.springwebfinalproject.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;


import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoSpyBean
    private UserService userService;

    @MockitoSpyBean
    private PetService petService;

    @BeforeEach
    void setUp() {
        petService.resetForTests();
        userService.resetForTests();
    }

    @Test
    void shouldCreatePetAndAppearInOwnerPets() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Anna", "email": "anna@example.com", "age": 22}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Murzik", "userId": 1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Murzik"))
                .andExpect(jsonPath("$.userId").value(1));

        mockMvc.perform(get("/pets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Murzik"))
                .andExpect(jsonPath("$.userId").value(1));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pets", hasSize(1)))
                .andExpect(jsonPath("$.pets[0].id").value(1))
                .andExpect(jsonPath("$.pets[0].name").value("Murzik"));
    }

    @Test
    void shouldRenamePetAndReflectInOwner() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Anna", "email": "anna@example.com", "age": 22}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Sharik", "userId": 1}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/pets/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Bobik"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Bobik"))
                .andExpect(jsonPath("$.userId").value(1));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pets[0].name").value("Bobik"));
    }

    @Test
    void shouldDeletePetAndRemoveFromOwner() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Anna", "email": "anna@example.com", "age": 22}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Kesha", "userId": 1}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/pets/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/pets/1"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pets", hasSize(0)));
    }

    @Test
    void shouldReturn400WhenPetValidationFails() throws Exception {
        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "userId": -1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.detailedMessage").isNotEmpty())
                .andExpect(jsonPath("$.errorTime").isNotEmpty());
    }

    @Test
    void shouldReturn404WhenOwnerDoesNotExist() throws Exception {
        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Buddy", "userId": 999}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"))
                .andExpect(jsonPath("$.detailedMessage").value("User with id=999 not found"))
                .andExpect(jsonPath("$.errorTime").isNotEmpty());
    }
}
