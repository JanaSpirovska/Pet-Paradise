package com.example.PetParadise.controller;

import com.example.PetParadise.entity.Customer;
import com.example.PetParadise.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping("/customers")
    public ResponseEntity<Page<Customer>> getAllCustomers(@PageableDefault(size = 10) Pageable pageable) {

        if (pageable.getPageSize() > 100) {
            pageable = Pageable.ofSize(100).withPage(pageable.getPageNumber());
        }

        return ResponseEntity.ok(customerService.getAllCustomers(pageable));
    }

    @PostMapping("/customers")
    public ResponseEntity<Customer> createCustomer(@Valid @RequestBody Customer customer) {
        return ResponseEntity.ok(customerService.createCustomer(customer));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> editCustomer(@PathVariable Long id, @Valid @RequestBody Customer updatedCustomer) {

        Customer editedCustomer = customerService.updateCustomer(id, updatedCustomer);

        return ResponseEntity.ok(editedCustomer);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Customer> deleteCustomer(@PathVariable Long id) {

        customerService.deleteCustomer(id);

        return ResponseEntity.ok().build();
    }


}
