package com.example.PetParadise.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The seeded accounts start with plain-text passwords, like the accounts on the live server. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PasswordHashingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private JwtUtil jwtUtil;

    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"));
    }

    private ResultActions register(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(customerJson(email, password)));
    }

    private String customerJson(String email, String password) {
        return "{\"name\":\"Ana\",\"email\":\"" + email + "\",\"password\":\"" + password
                + "\",\"hasYard\":true,\"hasKids\":false,\"activityLevel\":\"LOW\",\"preferredSpecies\":\"CAT\"}";
    }

    private String storedPassword(String email) {
        return jdbcTemplate.queryForObject("SELECT password FROM customer WHERE email = ?", String.class, email);
    }

    @Test
    void existingAccountsAreHashedAndKeepTheirPassword() throws Exception {
        assertTrue(storedPassword("staff@petparadise.com").startsWith("$2"));
        assertTrue(storedPassword("marko@example.com").startsWith("$2"));

        login("staff@petparadise.com", "staff123")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("STAFF"));
        login("marko@example.com", "marko123").andExpect(status().isOk());
    }

    @Test
    void wrongPasswordsAndTheHashItselfAreRefused() throws Exception {
        login("marko@example.com", "wrong").andExpect(status().isUnauthorized());
        login("marko@example.com", storedPassword("marko@example.com")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"marko@example.com\"}")).andExpect(status().isUnauthorized());
    }

    @Test
    void registrationStoresAHashAndTheNewAccountCanSignIn() throws Exception {
        register("ana@example.com", "ana12345").andExpect(status().isOk());

        assertTrue(storedPassword("ana@example.com").startsWith("$2"));
        login("ana@example.com", "ana12345").andExpect(status().isOk());
    }

    @Test
    void registrationNeedsAPassword() throws Exception {
        register("ana@example.com", "").andExpect(status().isBadRequest());
    }

    @Test
    void customersAddedByStaffAreHashedToo() throws Exception {
        mockMvc.perform(post("/customers/customers")
                .header("Authorization", "Bearer " + jwtUtil.generateToken(1L, "staff@petparadise.com", "STAFF"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(customerJson("ivo@example.com", "ivo12345"))).andExpect(status().isOk());

        login("ivo@example.com", "ivo12345").andExpect(status().isOk());
    }
}
