package com.trupper.service;

import com.trupper.domain.Product;
import com.trupper.repository.ProductRepository;
import com.trupper.web.Dtos.ProductRequest;
import com.trupper.web.Dtos.ProductResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ProductService {

    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    public ProductResponse create(ProductRequest r) {
        Product p = new Product();
        apply(p, r);
        return ProductResponse.of(repo.saveAndFlush(p));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return repo.findAll().stream().map(ProductResponse::of).toList();
    }

    /** Matches name or code (contains, ignoring case) and, when the text is a number, the product id. */
    @Transactional(readOnly = true)
    public List<ProductResponse> search(String query) {
        String q = query == null ? "" : query.trim();
        Map<Long, Product> found = new LinkedHashMap<>();
        repo.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(q, q).forEach(p -> found.put(p.getId(), p));
        try {
            repo.findById(Long.parseLong(q)).ifPresent(p -> found.putIfAbsent(p.getId(), p));
        } catch (NumberFormatException ignored) {
            // not an id
        }
        return found.values().stream().map(ProductResponse::of).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return ProductResponse.of(get(id));
    }

    public ProductResponse update(Long id, ProductRequest r) {
        Product p = get(id);
        apply(p, r);
        return ProductResponse.of(repo.saveAndFlush(p));
    }

    /** Partial update: only non-null arguments are changed. */
    public ProductResponse patch(Long id, String code, String name, String description, BigDecimal price) {
        Product p = get(id);
        if (code != null) p.setCode(code);
        if (name != null) p.setName(name);
        if (description != null) p.setDescription(description);
        if (price != null) {
            if (price.signum() < 0) throw new IllegalArgumentException("Price must not be negative");
            p.setPrice(price);
        }
        return ProductResponse.of(repo.saveAndFlush(p));
    }

    public void delete(Long id) {
        repo.delete(get(id));
        repo.flush(); // surfaces FK violations (product used in an order) here
    }

    Product get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Product", id));
    }

    private void apply(Product p, ProductRequest r) {
        p.setCode(r.code());
        p.setName(r.name());
        p.setDescription(r.description());
        p.setPrice(r.price());
    }
}
