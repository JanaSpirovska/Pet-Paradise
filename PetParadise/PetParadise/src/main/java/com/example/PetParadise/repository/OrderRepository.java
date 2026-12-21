package com.example.PetParadise.repository;

import com.example.PetParadise.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
<<<<<<< HEAD
=======
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

<<<<<<< HEAD
    Page<Order> findByCustomer_IdAndDeletedAtIsNull(Long customerId, Pageable pageable);

    Page<Order> findByDeletedAtIsNull(Pageable pageable);

}
=======
    Page<Order> findByCustomerIdAndDeletedAtIsNull(Long customerId, Pageable pageable);

    Page<Order> findByDeletedAtIsNull(Pageable pageable);

}
>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
