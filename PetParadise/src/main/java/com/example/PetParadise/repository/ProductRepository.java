package com.example.PetParadise.repository;

import com.example.PetParadise.entity.Product;
import com.example.PetParadise.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProductRepository extends JpaRepository<Product,Long> {
    Page<Product> findByStatusNot(ProductStatus status, Pageable pageable);

    Product save(Product product);

}
