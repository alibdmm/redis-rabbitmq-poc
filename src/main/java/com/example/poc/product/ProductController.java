package com.example.poc.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProductController {

    private final ProductService service;
    private final AtomicLong requests = new AtomicLong();

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping("/products/{id}")
    public ProductDto get(@PathVariable Long id) {
        requests.incrementAndGet();
        return service.getById(id);
    }

    @PutMapping("/products/{id}/price")
    public ProductDto changePrice(@PathVariable Long id, @Valid @RequestBody PriceRequest request) {
        return service.changePrice(id, request.price());
    }

    /** Uygulama açıldığından beri gelen ürün isteği ve veritabanına inen okuma sayısı. */
    @GetMapping("/stats")
    public Stats stats() {
        long db = service.dbReadCount();
        long total = requests.get();
        return new Stats(total, db, Math.max(0, total - db));
    }

    public record PriceRequest(@NotNull @Positive BigDecimal price) {
    }

    public record Stats(long productRequests, long dbReads, long servedFromRedis) {
    }
}
