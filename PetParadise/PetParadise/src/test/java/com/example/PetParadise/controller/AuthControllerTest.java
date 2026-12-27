package com.example.PetParadise.controller;

import com.example.PetParadise.entity.Customer;
import com.example.PetParadise.enums.Role;
import com.example.PetParadise.repository.CustomerRepository;
import com.example.PetParadise.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {
    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private JwtUtil jwtUtil;

    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(4);

    @InjectMocks
    private AuthController authController;

    @Test
    void registrationAlwaysCreatesAdopterEvenWhenStaffRoleIsSubmitted() {
        Customer request = new Customer();
        request.setName("New Customer");
        request.setEmail("new@example.com");
        request.setPassword("secret123");
        request.setRole(Role.STAFF);

        when(customerRepository.findByEmailAndDeletedAtIsNull(request.getEmail()))
                .thenReturn(Optional.empty());
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer saved = invocation.getArgument(0);
            saved.setId(42L);
            return saved;
        });
        when(jwtUtil.generateToken(42L, request.getEmail(), Role.ADOPTER.name()))
                .thenReturn("adopter-token");

        ResponseEntity<?> response = authController.register(request);

        assertEquals(Role.ADOPTER, request.getRole());
        assertEquals(Map.of(
                "token", "adopter-token",
                "customerId", 42L,
                "name", "New Customer",
                "role", "ADOPTER"
        ), response.getBody());
        verify(jwtUtil).generateToken(42L, request.getEmail(), Role.ADOPTER.name());
    }
}
