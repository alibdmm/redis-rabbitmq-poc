package com.example.poc.product;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    private Long id;
    private String name;
    private BigDecimal price;
    private int stock;

    protected Product() {
    }

    public void changePrice(BigDecimal newPrice) {
        this.price = newPrice;
    }

    public ProductDto toDto() {
        return new ProductDto(id, name, price, stock);
    }
}
