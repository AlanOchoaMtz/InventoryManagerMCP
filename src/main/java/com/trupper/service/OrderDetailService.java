package com.trupper.service;

import com.trupper.domain.OrderDetail;
import com.trupper.repository.OrderDetailRepository;
import com.trupper.web.Dtos.OrderDetailRequest;
import com.trupper.web.Dtos.OrderDetailResponse;
import com.trupper.web.Dtos.OrderDetailUpdateRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderDetailService {

    private final OrderDetailRepository repo;
    private final OrderService orders;
    private final ProductService products;

    public OrderDetailService(OrderDetailRepository repo, OrderService orders, ProductService products) {
        this.repo = repo;
        this.orders = orders;
        this.products = products;
    }

    public OrderDetailResponse create(OrderDetailRequest r) {
        OrderDetail d = new OrderDetail();
        d.setOrder(orders.get(r.orderId()));
        d.setLine(products.get(r.productId()), r.quantity(), r.price());
        return OrderDetailResponse.of(repo.saveAndFlush(d));
    }

    @Transactional(readOnly = true)
    public List<OrderDetailResponse> findAll() {
        return repo.findAll().stream().map(OrderDetailResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderDetailResponse> findByOrderId(Long orderId) {
        orders.get(orderId); // 404 if the order does not exist
        return repo.findByOrderId(orderId).stream().map(OrderDetailResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse findById(Long id) {
        return OrderDetailResponse.of(get(id));
    }

    public OrderDetailResponse update(Long id, OrderDetailUpdateRequest r) {
        OrderDetail d = get(id);
        d.setLine(products.get(r.productId()), r.quantity(), r.price());
        return OrderDetailResponse.of(repo.saveAndFlush(d));
    }

    public void delete(Long id) {
        OrderDetail d = get(id);
        d.getOrder().getDetails().remove(d);
        repo.delete(d);
    }

    private OrderDetail get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("OrderDetail", id));
    }
}
