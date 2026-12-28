package com.eshop.product.dto;

import java.math.BigDecimal;

public record ProductResponse(Integer id, String name, BigDecimal price) {
}
