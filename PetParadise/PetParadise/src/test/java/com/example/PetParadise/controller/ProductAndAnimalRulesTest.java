package com.example.PetParadise.controller;

import com.example.PetParadise.entity.Product;
import com.example.PetParadise.enums.ProductStatus;
import com.example.PetParadise.repository.ProductRepository;
import com.example.PetParadise.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Runs against the seeded in-memory database; every change is undone after each test. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProductAndAnimalRulesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ProductRepository productRepository;

    private ResultActions sendAsStaff(HttpMethod method, String url, String json) throws Exception {
        String token = jwtUtil.generateToken(1L, "staff@petparadise.com", "STAFF");
        return mockMvc.perform(request(method, url)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private void setStock(int quantity, ProductStatus status) {
        Product product = productRepository.findById(1L).orElseThrow();
        product.setQuantity(quantity);
        product.setProductStatus(status);
        productRepository.saveAndFlush(product);
    }

    private ResultActions updateStock(int quantity) throws Exception {
        return sendAsStaff(HttpMethod.PUT, "/products/1",
                "{\"name\":\"Kibble\",\"description\":\"Dry food\",\"category\":\"FOOD\",\"price\":10,\"quantity\":" + quantity + "}");
    }

    private ResultActions createProduct(String price) throws Exception {
        return sendAsStaff(HttpMethod.POST, "/products/products",
                "{\"name\":\"Rope\",\"description\":\"Strong\",\"category\":\"TOY\",\"price\":" + price
                        + ",\"quantity\":3,\"productStatus\":\"AVAILABLE\"}");
    }

    private ResultActions createAnimal(int age) throws Exception {
        return sendAsStaff(HttpMethod.POST, "/animals/animals",
                "{\"animalName\":\"Luna\",\"species\":\"CAT\",\"breed\":\"Siamese\",\"age\":" + age + "}");
    }

    private ResultActions editAnimalAge(int age) throws Exception {
        return sendAsStaff(HttpMethod.PUT, "/animals/1",
                "{\"animalName\":\"Max\",\"species\":\"DOG\",\"breed\":\"Labrador\",\"age\":" + age + "}");
    }

    @Test
    void staffCanRestockASoldOutProduct() throws Exception {
        setStock(0, ProductStatus.OUT_OF_STOCK);

        updateStock(1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(1))
                .andExpect(jsonPath("$.productStatus").value("AVAILABLE"));
    }

    @Test
    void removingTheLastItemMarksTheProductOutOfStock() throws Exception {
        setStock(1, ProductStatus.AVAILABLE);

        updateStock(0)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productStatus").value("OUT_OF_STOCK"));
    }

    @Test
    void aDeletedProductStillCannotBeEdited() throws Exception {
        setStock(1, ProductStatus.DELETED);

        updateStock(2).andExpect(status().isConflict());
    }

    @Test
    void aProductNeedsAPositivePrice() throws Exception {
        createProduct("-5").andExpect(status().isBadRequest());
        createProduct("5").andExpect(status().isOk());
    }

    @Test
    void anAnimalCannotHaveANegativeAge() throws Exception {
        createAnimal(-3).andExpect(status().isBadRequest());
        createAnimal(0).andExpect(status().isOk());
    }

    @Test
    void missingItemsAreNotFound() throws Exception {
        sendAsStaff(HttpMethod.GET, "/animals/999999", "").andExpect(status().isNotFound());
        sendAsStaff(HttpMethod.GET, "/products/999999", "").andExpect(status().isNotFound());
        sendAsStaff(HttpMethod.GET, "/appointments/999999", "").andExpect(status().isNotFound());
        sendAsStaff(HttpMethod.GET, "/customers/999999", "").andExpect(status().isNotFound());
    }

    @Test
    void editingCannotMakeAgeOrStockNegative() throws Exception {
        editAnimalAge(-1).andExpect(status().isBadRequest());
        editAnimalAge(4).andExpect(status().isOk()).andExpect(jsonPath("$.age").value(4));
        updateStock(-1).andExpect(status().isBadRequest());
    }
}
