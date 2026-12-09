package com.trupper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CrudFlowTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private JsonNode create(String url, String body) throws Exception {
        String res = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(res);
    }

    @Test
    void fullFlow() throws Exception {
        long clientId = create("/api/clients", "{\"name\":\"T\",\"rfc\":\"CRUD010101XXX\",\"rs\":\"Test SA\"}").get("id").asLong();
        String productBody = "{\"code\":\"CRUD-P1\",\"name\":\"Pieza\",\"description\":\"d\",\"price\":10.50}";
        long p1 = create("/api/products", productBody).get("id").asLong();
        long p2 = create("/api/products", "{\"code\":\"CRUD-P2\",\"name\":\"Otra\",\"price\":3}").get("id").asLong();

        // unique code
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(productBody))
                .andExpect(status().isConflict());

        long orderId = create("/api/orders", "{\"clientId\":" + clientId + "}").get("id").asLong();

        // many lines per order
        long d1 = create("/api/order-details", "{\"orderId\":" + orderId + ",\"productId\":" + p1 + ",\"quantity\":2}").get("id").asLong();
        create("/api/order-details", "{\"orderId\":" + orderId + ",\"productId\":" + p2 + ",\"quantity\":1}");

        mvc.perform(get("/api/orders/" + orderId + "/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].price").value(10.50)); // defaulted from product

        // referenced records cannot be deleted
        mvc.perform(delete("/api/products/" + p1)).andExpect(status().isConflict());
        mvc.perform(delete("/api/clients/" + clientId)).andExpect(status().isConflict());

        // update a line
        mvc.perform(put("/api/order-details/" + d1).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + p1 + ",\"quantity\":5,\"price\":9.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(5))
                .andExpect(jsonPath("$.price").value(9.00));

        // deleting the order removes its lines, then the others can go
        mvc.perform(delete("/api/orders/" + orderId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/order-details/" + d1)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/products/" + p1)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/products/" + p2)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/clients/" + clientId)).andExpect(status().isNoContent());
    }

    @Test
    void validationAndNotFound() throws Exception {
        mvc.perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/products/999999")).andExpect(status().isNotFound());
    }
}
