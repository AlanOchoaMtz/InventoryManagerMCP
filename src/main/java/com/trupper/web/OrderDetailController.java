package com.trupper.web;

import com.trupper.service.OrderDetailService;
import com.trupper.web.Dtos.OrderDetailRequest;
import com.trupper.web.Dtos.OrderDetailResponse;
import com.trupper.web.Dtos.OrderDetailUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order-details")
public class OrderDetailController {

    private final OrderDetailService service;

    public OrderDetailController(OrderDetailService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    OrderDetailResponse create(@Valid @RequestBody OrderDetailRequest r) { return service.create(r); }

    @GetMapping
    List<OrderDetailResponse> list() { return service.findAll(); }

    @GetMapping("/{id}")
    OrderDetailResponse get(@PathVariable Long id) { return service.findById(id); }

    @PutMapping("/{id}")
    OrderDetailResponse update(@PathVariable Long id, @Valid @RequestBody OrderDetailUpdateRequest r) {
        return service.update(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) { service.delete(id); }
}
