package org.example.springwebfinalproject;

import org.example.springwebfinalproject.pet.PetService;
import org.example.springwebfinalproject.user.UserService;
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
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoSpyBean
    private UserService userService;

    @MockitoSpyBean
    private PetService petService;

    @Test
    void shouldCreateAndGetUser() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bob",
                                  "email": "bob@example.com",
                                  "age": 67
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Bob"))
                .andExpect(jsonPath("$.email").value("bob@example.com"))
                .andExpect(jsonPath("$.age").value(67))
                .andExpect(jsonPath("$.pets", hasSize(0)));

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Bob"))
                .andExpect(jsonPath("$.email").value("bob@example.com"))
                .andExpect(jsonPath("$.age").value(67));
    }

    @Test
    void shouldUpdateUserAndKeepPets() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Ivan", "email": "ivan@example.com", "age": 25}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Barsik", "userId": 1}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Ivan Petrov", "email": "ivan.p@example.com", "age": 26}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ivan Petrov"))
                .andExpect(jsonPath("$.email").value("ivan.p@example.com"))
                .andExpect(jsonPath("$.age").value(26))
                .andExpect(jsonPath("$.pets", hasSize(1)))
                .andExpect(jsonPath("$.pets[0].name").value("Barsik"));
    }

    @Test
    void shouldDeleteUserAndCascadeDeletePets() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Oleg", "email": "oleg@example.com", "age": 30}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Rex", "userId": 1}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.detailedMessage").exists())
                .andExpect(jsonPath("$.errorTime").exists());

        mockMvc.perform(get("/pets/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenUserValidationFails() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "wrong-email",
                                  "age": -5
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.detailedMessage").isNotEmpty())
                .andExpect(jsonPath("$.errorTime").isNotEmpty());
    }

    @Test
    void shouldReturn404WhenUserNotFound() throws Exception {
        mockMvc.perform(get("/users/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"))
                .andExpect(jsonPath("$.detailedMessage").value("User with id=999 not found"))
                .andExpect(jsonPath("$.errorTime").isNotEmpty());
    }
}

