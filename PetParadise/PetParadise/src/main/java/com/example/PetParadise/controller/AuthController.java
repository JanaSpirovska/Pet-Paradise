package com.example.PetParadise.controller;

import com.example.PetParadise.entity.Customer;
import com.example.PetParadise.enums.Role;
import com.example.PetParadise.repository.CustomerRepository;
import com.example.PetParadise.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Customer newCustomer) {
        if (customerRepository.findByEmailAndDeletedAtIsNull(newCustomer.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Email already registered"));
        }
        if (newCustomer.getPassword() == null || newCustomer.getPassword().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Password is required"));
        }
        newCustomer.setPassword(passwordEncoder.encode(newCustomer.getPassword()));
        newCustomer.setRole(Role.ADOPTER);
        Customer saved = customerRepository.save(newCustomer);
        String token = jwtUtil.generateToken(saved.getId(), saved.getEmail(), saved.getRole().name());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "customerId", saved.getId(),
                "name", saved.getName(),
                "role", saved.getRole().name()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");

        Optional<Customer> found = customerRepository.findByEmailAndDeletedAtIsNull(email);
        if (password == null || found.isEmpty() || !passwordEncoder.matches(password, found.get().getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid email or password"));
        }

        Customer user = found.get();
        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "customerId", user.getId(),
                "name", user.getName(),
                "role", user.getRole().name()
        ));
    }
}
