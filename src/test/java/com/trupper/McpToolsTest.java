package com.trupper;

import com.trupper.mcp.McpTools;
import com.trupper.service.NotFoundException;
import com.trupper.web.Dtos.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class McpToolsTest {

    @Autowired McpTools tools;

    @Test
    void clientsProductsAndOrders() {
        ClientResponse client = tools.createClient("Mcp Cliente", "MCP010101XXX", "Mcp SA");
        assertEquals(client.id(), tools.searchClient("mcp010101").get(0).id()); // by RFC, case-insensitive
        assertEquals(client.id(), tools.searchClient("Mcp Cli").get(0).id());   // by name

        ProductResponse p1 = tools.createProduct("MCP-1", "Sierra", "desc", new BigDecimal("50.00"));
        ProductResponse p2 = tools.createProduct("MCP-2", "Lima", null, new BigDecimal("5.00"));
        assertEquals(1, tools.searchProduct("MCP-1").size());                   // by code
        assertEquals(1, tools.searchProduct("sierra").size());                  // by name
        assertEquals(p2.id(), tools.searchProduct(String.valueOf(p2.id())).get(0).id()); // by id
        assertThrows(DataIntegrityViolationException.class,
                () -> tools.createProduct("MCP-1", "Dup", null, BigDecimal.ONE));

        // partial update: only the id is mandatory
        ProductResponse updated = tools.updateProduct(p1.id(), null, null, null, new BigDecimal("55.00"));
        assertEquals(new BigDecimal("55.00"), updated.price());
        assertEquals("Sierra", updated.name());
        ClientResponse cu = tools.updateClient(client.id(), "Nuevo Nombre", null, null);
        assertEquals("Nuevo Nombre", cu.name());
        assertEquals("MCP010101XXX", cu.rfc());

        OrderResponse order = tools.createOrder(client.id(),
                List.of(new LineRequest(p1.id(), 2, null), new LineRequest(p2.id(), 1, new BigDecimal("4.00"))));
        assertEquals(2, order.details().size());
        assertEquals(new BigDecimal("55.00"), order.details().get(0).price());
        assertEquals(new BigDecimal("4.00"), order.details().get(1).price());
        assertEquals(order.id(), tools.getOrder(order.id()).id());
        assertTrue(tools.listOrders(client.id()).stream().anyMatch(o -> o.id().equals(order.id())));

        assertThrows(IllegalArgumentException.class, () -> tools.createOrder(client.id(), List.of()));
        assertThrows(NotFoundException.class, () -> tools.createOrder(client.id(), List.of(new LineRequest(999999L, 1, null))));

        // in use -> cannot delete
        assertThrows(DataIntegrityViolationException.class, () -> tools.deleteProduct(p1.id()));
        assertThrows(DataIntegrityViolationException.class, () -> tools.deleteClient(client.id()));

        tools.deleteOrder(order.id());
        assertThrows(NotFoundException.class, () -> tools.getOrder(order.id()));
        tools.deleteProduct(p1.id());
        tools.deleteProduct(p2.id());
        tools.deleteClient(client.id());
        assertTrue(tools.searchClient("MCP010101").isEmpty());
    }
}
