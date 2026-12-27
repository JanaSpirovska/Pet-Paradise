package com.example.PetParadise.service;

import com.example.PetParadise.entity.Customer;
import com.example.PetParadise.exception.ResourceNotFoundException;
import com.example.PetParadise.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Page<Customer> getAllCustomers(Pageable pageable) {
        return customerRepository.findByDeletedAtIsNull(pageable);
    }

    public Customer getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found!"));

        if (customer.getDeletedAt() != null) {
            throw new ResourceNotFoundException("Customer is deleted");
        }

        return customer;
    }


    public Customer createCustomer(Customer customer) {

        if (customer.getPassword() != null) {
            customer.setPassword(passwordEncoder.encode(customer.getPassword()));
        }

        Customer saved = customerRepository.save(customer);

        auditLogService.log(
                "CREATE",
                "CUSTOMER",
                saved.getId()
        );

        return saved;

    }

    public Customer updateCustomer(Long id, Customer updatedCustomer) {

        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found!"));


        customer.setName(updatedCustomer.getName());
        customer.setEmail(updatedCustomer.getEmail());
        customer.setHasKids(updatedCustomer.doTheyHaveKids());
        customer.setHasYard(updatedCustomer.doTheyHaveAYard());
        customer.setPreferredSpecies(updatedCustomer.getPreferredSpecies());
        customer.setActivityLevel(updatedCustomer.getActivityLevel());

        Customer saved = customerRepository.save(customer);

    auditLogService.log(
            "UPDATE",
            "CUSTOMER",
            saved.getId()
    );
        return saved;
    }

    @Transactional
    public void deleteCustomer(Long id) {

        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found!"));

        if (customer.getDeletedAt() != null) {
            throw new ResourceNotFoundException("Cannot delete an already deleted customer");
        }

        customerRepository.save(customer);

        auditLogService.log(
                "DELETE",
                "CUSTOMER",
                customer.getId()
        );

    }
}
