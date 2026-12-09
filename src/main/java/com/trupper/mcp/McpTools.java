package com.trupper.mcp;

import com.trupper.service.ClientService;
import com.trupper.service.OrderService;
import com.trupper.service.ProductService;
import com.trupper.web.Dtos.ClientRequest;
import com.trupper.web.Dtos.ClientResponse;
import com.trupper.web.Dtos.LineRequest;
import com.trupper.web.Dtos.OrderResponse;
import com.trupper.web.Dtos.ProductRequest;
import com.trupper.web.Dtos.ProductResponse;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Tools exposed through the MCP server: full management of orders, products and clients. */
@Component
public class McpTools {

    private final OrderService orders;
    private final ProductService products;
    private final ClientService clients;

    public McpTools(OrderService orders, ProductService products, ClientService clients) {
        this.orders = orders;
        this.products = products;
        this.clients = clients;
    }

    // ---------------------------------------------------------------- Orders

    @Tool(description = "Create an order for a client with one line per product. "
            + "If a line has no price, the product's current price is used.")
    public OrderResponse createOrder(
            @ToolParam(description = "Id of an existing client") Long clientId,
            @ToolParam(description = "Product lines: productId, quantity (>= 1) and optional unit price") List<LineRequest> products) {
        return orders.createWithLines(clientId, products);
    }

    @Tool(description = "List orders with their product lines, optionally only those of one client")
    public List<OrderResponse> listOrders(
            @ToolParam(description = "Only orders of this client id", required = false) Long clientId) {
        return orders.findAll(clientId);
    }

    @Tool(description = "Get one order, with its product lines, by id")
    public OrderResponse getOrder(@ToolParam(description = "Order id") Long id) {
        return orders.findById(id);
    }

    @Tool(description = "Delete an order and its product lines")
    public String deleteOrder(@ToolParam(description = "Order id") Long id) {
        orders.delete(id);
        return "Order " + id + " deleted";
    }

    // -------------------------------------------------------------- Products

    @Tool(description = "List all products")
    public List<ProductResponse> listProducts() {
        return products.findAll();
    }

    @Tool(description = "Search products by name or code (partial, case-insensitive) or by exact id")
    public List<ProductResponse> searchProduct(
            @ToolParam(description = "Part of the name or code, or a product id") String query) {
        return products.search(query);
    }

    @Tool(description = "Create a product. The code must be unique.")
    public ProductResponse createProduct(
            @ToolParam(description = "Unique product code (e.g. SKU)") String code,
            @ToolParam(description = "Product name") String name,
            @ToolParam(description = "Product description", required = false) String description,
            @ToolParam(description = "Unit price, 0 or more") BigDecimal price) {
        return products.create(new ProductRequest(code, name, description, price));
    }

    @Tool(description = "Update a product. Only the id is mandatory; fields that are omitted stay unchanged.")
    public ProductResponse updateProduct(
            @ToolParam(description = "Product id") Long id,
            @ToolParam(description = "New unique code", required = false) String code,
            @ToolParam(description = "New name", required = false) String name,
            @ToolParam(description = "New description", required = false) String description,
            @ToolParam(description = "New unit price", required = false) BigDecimal price) {
        return products.patch(id, code, name, description, price);
    }

    @Tool(description = "Delete a product. Fails if it is used in an order.")
    public String deleteProduct(@ToolParam(description = "Product id") Long id) {
        products.delete(id);
        return "Product " + id + " deleted";
    }

    // --------------------------------------------------------------- Clients

    @Tool(description = "List all clients")
    public List<ClientResponse> listClients() {
        return clients.findAll();
    }

    @Tool(description = "Search clients by name or RFC (partial, case-insensitive)")
    public List<ClientResponse> searchClient(@ToolParam(description = "Part of the name or RFC") String query) {
        return clients.search(query);
    }

    @Tool(description = "Create a client. The RFC must be unique.")
    public ClientResponse createClient(
            @ToolParam(description = "Client name") String name,
            @ToolParam(description = "RFC (tax id), unique") String rfc,
            @ToolParam(description = "RS (razón social)") String rs) {
        return clients.create(new ClientRequest(name, rfc, rs));
    }

    @Tool(description = "Update a client. Only the id is mandatory; fields that are omitted stay unchanged.")
    public ClientResponse updateClient(
            @ToolParam(description = "Client id") Long id,
            @ToolParam(description = "New name", required = false) String name,
            @ToolParam(description = "New RFC", required = false) String rfc,
            @ToolParam(description = "New RS (razón social)", required = false) String rs) {
        return clients.patch(id, name, rfc, rs);
    }

    @Tool(description = "Delete a client. Fails if the client has orders.")
    public String deleteClient(@ToolParam(description = "Client id") Long id) {
        clients.delete(id);
        return "Client " + id + " deleted";
    }
}
