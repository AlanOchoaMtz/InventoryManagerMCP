package com.trupper.service;

import com.trupper.domain.Client;
import com.trupper.domain.Order;
import com.trupper.domain.OrderDetail;
import com.trupper.repository.OrderRepository;
import com.trupper.web.Dtos.LineRequest;
import com.trupper.web.Dtos.OrderRequest;
import com.trupper.web.Dtos.OrderResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository repo;
    private final ClientService clients;
    private final ProductService products;

    public OrderService(OrderRepository repo, ClientService clients, ProductService products) {
        this.repo = repo;
        this.clients = clients;
        this.products = products;
    }

    public OrderResponse create(OrderRequest r) {
        Order o = new Order();
        o.setClient(clients.get(r.clientId()));
        return OrderResponse.of(repo.saveAndFlush(o));
    }

    /** Creates an order together with one detail line per product, in a single transaction. */
    public OrderResponse createWithLines(Long clientId, List<LineRequest> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one product");
        }
        Order o = new Order();
        o.setClient(clients.get(clientId));
        for (LineRequest l : lines) {
            if (l.quantity() < 1) {
                throw new IllegalArgumentException("Quantity must be at least 1");
            }
            OrderDetail d = new OrderDetail();
            d.setOrder(o);
            d.setLine(products.get(l.productId()), l.quantity(), l.price());
            o.getDetails().add(d);
        }
        return OrderResponse.of(repo.saveAndFlush(o));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll(Long clientId) {
        List<Order> orders = clientId == null ? repo.findAll() : repo.findByClientId(clientId);
        return orders.stream().map(OrderResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        return OrderResponse.of(get(id));
    }

    public OrderResponse update(Long id, OrderRequest r) {
        Order o = get(id);
        Client c = clients.get(r.clientId());
        o.setClient(c);
        return OrderResponse.of(repo.saveAndFlush(o));
    }

    public void delete(Long id) {
        repo.delete(get(id)); // cascades to its detail lines
    }

    Order get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Order", id));
    }
}
