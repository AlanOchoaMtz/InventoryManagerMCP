package com.trupper.web;

import com.trupper.service.ProductService;
import com.trupper.web.Dtos.ProductRequest;
import com.trupper.web.Dtos.ProductResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ProductResponse create(@Valid @RequestBody ProductRequest r) { return service.create(r); }

    @GetMapping
    List<ProductResponse> list() { return service.findAll(); }

    @GetMapping("/{id}")
    ProductResponse get(@PathVariable Long id) { return service.findById(id); }

    @PutMapping("/{id}")
    ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest r) { return service.update(id, r); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) { service.delete(id); }
}
