package com.example.poc.product;

import com.example.poc.config.CacheConfig;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final AtomicLong dbReads = new AtomicLong();

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    /** Cache-aside: değer Redis'te varsa bu metodun gövdesi hiç çalışmaz. */
    @Cacheable(cacheNames = CacheConfig.PRODUCTS, key = "#id")
    public ProductDto getById(Long id) {
        dbReads.incrementAndGet();
        return find(id).toDto();
    }

    @Transactional
    @CacheEvict(cacheNames = CacheConfig.PRODUCTS, key = "#id")
    public ProductDto changePrice(Long id, BigDecimal price) {
        Product product = find(id);
        product.changePrice(price);
        return product.toDto();
    }

    public long dbReadCount() {
        return dbReads.get();
    }

    private Product find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ürün bulunamadı"));
    }
}
