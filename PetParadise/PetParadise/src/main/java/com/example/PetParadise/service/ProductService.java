package com.example.PetParadise.service;

import com.example.PetParadise.entity.Product;
import com.example.PetParadise.enums.ProductStatus;
import com.example.PetParadise.exception.ConflictException;
import com.example.PetParadise.exception.ResourceNotFoundException;
import com.example.PetParadise.repository.OrderRepository;
import com.example.PetParadise.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AuditLogService auditLogService;

    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findByStatusNot(ProductStatus.DELETED, pageable);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found!"));
    }

    public Product createProduct(Product product) {
        Product saved = productRepository.save(product);


        auditLogService.log(
                "CREATE",
                "PRODUCT",
                saved.getId()
        );
        return saved;
    }


    public Product updateProduct(Long id, Product updatedProduct) {

        Product product = getProductById(id);

        if (product.getProductStatus() == ProductStatus.DELETED) {
            throw new ConflictException("Cannot edit product which is already deleted!");
        }

        if (updatedProduct.getQuantity() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Number of items in stock must not be negative!");
        }

        product.setName(updatedProduct.getName());
        product.setDescription(updatedProduct.getDescription());
        product.setCategory(updatedProduct.getCategory());
        product.setQuantity(updatedProduct.getQuantity());
        // Restocking a sold-out product makes it available again
        product.setProductStatus(product.getQuantity() > 0 ? ProductStatus.AVAILABLE : ProductStatus.OUT_OF_STOCK);

        Product saved = productRepository.save(product);

        auditLogService.log(
                "UPDATE",
                "PRODUCT",
                saved.getId()
        );

        return saved;
    }

    @Transactional
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found!"));

        if (product.getProductStatus() ==  ProductStatus.DELETED) {
            throw new ConflictException("Cannot delete a product which is already deleted!");
        }

        product.setProductStatus(ProductStatus.DELETED);
        productRepository.save(product);

        auditLogService.log(
                "DELETE",
                "PRODUCT",
                product.getId()
        );
    }



}
