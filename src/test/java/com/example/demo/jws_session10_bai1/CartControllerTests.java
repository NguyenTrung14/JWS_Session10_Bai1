package com.example.demo.jws_session10_bai1;

import com.example.demo.jws_session10_bai1.repository.CartItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CartControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CartItemRepository cartItemRepository;

    @BeforeEach
    void setUp() {
        cartItemRepository.deleteAll();
    }

    @Test
    void addProductAccumulatesQuantityWhenItemAlreadyExists() throws Exception {
        String requestBody = """
                {
                  "userId": "U01",
                  "productId": "P123",
                  "quantity": 2
                }
                """;

        mockMvc.perform(post("/api/cart/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(2));

        mockMvc.perform(post("/api/cart/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(4));

        mockMvc.perform(get("/api/cart/U01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].productId").value("P123"))
                .andExpect(jsonPath("$[0].quantity").value(4));
    }

    @Test
    void addProductRejectsBlankProductIdAndZeroQuantity() throws Exception {
        String requestBody = """
                {
                  "userId": "U01",
                  "productId": "",
                  "quantity": 0
                }
                """;

        mockMvc.perform(post("/api/cart/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.productId").value("productId khong duoc de trong"))
                .andExpect(jsonPath("$.errors.quantity").value("quantity phai lon hon 0"));
    }
}
