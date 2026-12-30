package com.example.poc.order;

import com.example.poc.config.CacheConfig;
import com.example.poc.product.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final ProductRepository products;
    private final ApplicationEventPublisher events;

    public OrderService(OrderRepository orders, ProductRepository products, ApplicationEventPublisher events) {
        this.orders = orders;
        this.products = products;
        this.events = events;
    }

    /** Siparişi PENDING kaydeder; mesaj commit'ten sonra OrderPublisher ile gönderilir. */
    @Transactional
    public Order create(Long productId, int quantity) {
        if (!products.existsById(productId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ürün bulunamadı");
        }
        Order order = orders.save(new Order(productId, quantity));
        events.publishEvent(new OrderCreated(order.getId()));
        return order;
    }

    /** Aynı mesaj ikinci kez gelirse stok tekrar düşmez: yalnızca PENDING sipariş işlenir. */
    @Transactional
    @CacheEvict(cacheNames = CacheConfig.PRODUCTS, key = "#result.productId")
    public Order process(Long orderId) {
        Order order = orders.findForUpdate(orderId)
                .orElseThrow(() -> new IllegalStateException("Sipariş yok: " + orderId));
        if (order.getStatus() == OrderStatus.PENDING) {
            boolean reserved = products.decreaseStock(order.getProductId(), order.getQuantity()) == 1;
            order.finish(reserved ? OrderStatus.COMPLETED : OrderStatus.REJECTED);
        }
        return order;
    }

    public Order get(Long id) {
        return orders.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sipariş bulunamadı"));
    }
}
