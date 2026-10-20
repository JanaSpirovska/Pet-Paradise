package com.example.PetParadise.repository;

import com.example.PetParadise.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Page<Customer> findByDeletedAtIsNull(Pageable pageable);

    Customer save(Customer customer);

}
