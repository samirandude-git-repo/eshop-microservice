package com.eshop.product.dto;

import java.math.BigDecimal;

public record ProductRequest(Integer id, String name, BigDecimal price) {
}
