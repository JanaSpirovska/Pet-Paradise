package com.example.PetParadise.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Runs against the seeded in-memory database: 1 is staff, 2 and 3 are adopters. */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AccessRulesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    private String staff() {
        return jwtUtil.generateToken(1L, "staff@petparadise.com", "STAFF");
    }

    private String adopter() {
        return jwtUtil.generateToken(2L, "marko@example.com", "ADOPTER");
    }

    private ResultActions send(String token, HttpMethod method, String url, String json) throws Exception {
        MockHttpServletRequestBuilder builder = request(method, url).header("Authorization", "Bearer " + token);
        if (json != null) {
            builder.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mockMvc.perform(builder);
    }

    @Test
    void adopterCannotDoStaffActions() throws Exception {
        send(adopter(), HttpMethod.POST, "/animals/animals", "{}").andExpect(status().isForbidden());
        send(adopter(), HttpMethod.DELETE, "/animals/1", null).andExpect(status().isForbidden());
        send(adopter(), HttpMethod.POST, "/products/products", "{}").andExpect(status().isForbidden());
        send(adopter(), HttpMethod.PUT, "/products/1", "{}").andExpect(status().isForbidden());
        send(adopter(), HttpMethod.DELETE, "/products/1", null).andExpect(status().isForbidden());
        send(adopter(), HttpMethod.GET, "/customers/customers", null).andExpect(status().isForbidden());
        send(adopter(), HttpMethod.GET, "/appointments/appointments", null).andExpect(status().isForbidden());
        send(adopter(), HttpMethod.GET, "/orders", null).andExpect(status().isForbidden());
        send(adopter(), HttpMethod.GET, "/report/adoptions-by-breed", null).andExpect(status().isForbidden());
        send(adopter(), HttpMethod.HEAD, "/api/audit", null).andExpect(status().isForbidden());
    }

    @Test
    void adopterCanOnlyReachTheirOwnAccountAndOrders() throws Exception {
        send(adopter(), HttpMethod.GET, "/customers/2", null).andExpect(status().isOk());
        send(adopter(), HttpMethod.GET, "/customers/3", null).andExpect(status().isForbidden());
        send(adopter(), HttpMethod.DELETE, "/customers/3", null).andExpect(status().isForbidden());
        send(adopter(), HttpMethod.GET, "/orders/customer/2", null).andExpect(status().isOk());
        send(adopter(), HttpMethod.GET, "/orders/customer/3", null).andExpect(status().isForbidden());
        send(adopter(), HttpMethod.POST, "/orders?customerId=3", "{\"1\":1}").andExpect(status().isForbidden());
        send(adopter(), HttpMethod.POST, "/orders?customerId=2", "{\"1\":1}").andExpect(status().isCreated());
    }

    @Test
    void adopterCanAdoptButNotEditAnAnimalAndTheReportCountsIt() throws Exception {
        send(adopter(), HttpMethod.PUT, "/animals/3", "{\"status\":\"AVAILABLE\",\"animalName\":\"Changed\"}")
                .andExpect(status().isForbidden());

        send(adopter(), HttpMethod.PUT, "/animals/3", "{\"status\":\"ADOPTED\",\"animalName\":\"Changed\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ADOPTED"))
                .andExpect(jsonPath("$.animalName").value("Buddy"));

        send(staff(), HttpMethod.GET, "/report/adoptions-by-breed?size=100", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.breed == 'Beagle')].count").value(1));

        send(adopter(), HttpMethod.PUT, "/animals/3", "{\"status\":\"ADOPTED\"}").andExpect(status().isConflict());
    }

    @Test
    void staffCanStillManageTheShop() throws Exception {
        send(staff(), HttpMethod.GET, "/customers/3", null).andExpect(status().isOk());
        send(staff(), HttpMethod.GET, "/orders", null).andExpect(status().isOk());
        send(staff(), HttpMethod.GET, "/appointments/appointments", null).andExpect(status().isOk());
        send(staff(), HttpMethod.DELETE, "/animals/2", null).andExpect(status().isNoContent());
    }
}
