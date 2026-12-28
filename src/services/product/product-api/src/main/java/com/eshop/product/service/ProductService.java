package com.eshop.product.service;



import com.eshop.product.dto.ProductRequest;
import com.eshop.product.dto.ProductResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {
    Page<ProductResponse> findAll(Pageable pageable);
    ProductResponse findById(Integer id);
    ProductResponse create(ProductRequest request);
    void update(Integer id, ProductRequest request);
    void delete(Integer id);
}
