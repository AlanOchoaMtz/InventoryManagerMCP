package com.trupper.web;

import com.trupper.service.OrderDetailService;
import com.trupper.service.OrderService;
import com.trupper.web.Dtos.OrderDetailResponse;
import com.trupper.web.Dtos.OrderRequest;
import com.trupper.web.Dtos.OrderResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;
    private final OrderDetailService details;

    public OrderController(OrderService service, OrderDetailService details) {
        this.service = service;
        this.details = details;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    OrderResponse create(@Valid @RequestBody OrderRequest r) { return service.create(r); }

    @GetMapping
    List<OrderResponse> list(@RequestParam(required = false) Long clientId) { return service.findAll(clientId); }

    @GetMapping("/{id}")
    OrderResponse get(@PathVariable Long id) { return service.findById(id); }

    @GetMapping("/{id}/details")
    List<OrderDetailResponse> details(@PathVariable Long id) { return details.findByOrderId(id); }

    @PutMapping("/{id}")
    OrderResponse update(@PathVariable Long id, @Valid @RequestBody OrderRequest r) { return service.update(id, r); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) { service.delete(id); }
}
