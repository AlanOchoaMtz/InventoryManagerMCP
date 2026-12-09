package com.trupper.web;

import com.trupper.domain.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public final class Dtos {

    private Dtos() {}

    // ---- Client
    public record ClientRequest(@NotBlank String name, @NotBlank String rfc, @NotBlank String rs) {}

    public record ClientResponse(Long id, String name, String rfc, String rs) {
        public static ClientResponse of(Client c) {
            return new ClientResponse(c.getId(), c.getName(), c.getRfc(), c.getRs());
        }
    }

    // ---- Product
    public record ProductRequest(@NotBlank String code, @NotBlank String name, String description,
                                 @NotNull @PositiveOrZero BigDecimal price) {}

    public record ProductResponse(Long id, String code, String name, String description, BigDecimal price) {
        public static ProductResponse of(Product p) {
            return new ProductResponse(p.getId(), p.getCode(), p.getName(), p.getDescription(), p.getPrice());
        }
    }

    // ---- OrderDetail (one product line of an order)
    public record LineRequest(@NotNull Long productId, @Min(1) int quantity, @PositiveOrZero BigDecimal price) {}

    public record OrderDetailRequest(@NotNull Long orderId, @NotNull Long productId,
                                     @Min(1) int quantity, @PositiveOrZero BigDecimal price) {}

    public record OrderDetailUpdateRequest(@NotNull Long productId,
                                           @Min(1) int quantity, @PositiveOrZero BigDecimal price) {}

    public record OrderDetailResponse(Long id, Long orderId, Long productId, int quantity, BigDecimal price) {
        public static OrderDetailResponse of(OrderDetail d) {
            return new OrderDetailResponse(d.getId(), d.getOrder().getId(), d.getProduct().getId(),
                    d.getQuantity(), d.getPrice());
        }
    }

    // ---- Order
    public record OrderRequest(@NotNull Long clientId) {}

    public record OrderResponse(Long id, Long clientId, List<OrderDetailResponse> details) {
        public static OrderResponse of(Order o) {
            return new OrderResponse(o.getId(), o.getClient().getId(),
                    o.getDetails().stream().map(OrderDetailResponse::of).toList());
        }
    }
}
