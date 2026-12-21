package com.example.PetParadise.repository;

import com.example.PetParadise.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findByCustomer_IdAndDeletedAtIsNull(Long customerId, Pageable pageable);

    Page<Order> findByDeletedAtIsNull(Pageable pageable);

}
