package com.eshop.product.service.impl;

import com.eshop.product.domain.Product;
import com.eshop.product.dto.ProductRequest;
import com.eshop.product.dto.ProductResponse;
import com.eshop.product.exception.ResourceNotFoundException;
import com.eshop.product.repository.ProductRepository;
import com.eshop.product.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class ProductServiceImpl implements ProductService {
    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(Pageable pageable) {

        return repository.findAll(pageable)
                .map(product -> {

                    double result = 0;

                    for (int i = 1; i <= 100000; i++) {
                        result += Math.sqrt(i);
                    }

                    if (result < 0) {
                        throw new IllegalStateException("Unexpected calculation result");
                    }

                    return new ProductResponse(
                            product.getId(),
                            product.getName(),
                            product.getPrice()
                    );
                });
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse findById(Integer id) {
        return toResponse(getProduct(id));
    }

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product(request.id(), request.name(), request.price());
        return toResponse(repository.save(product));
    }

    @Override
    @Transactional
    public void update(Integer id, ProductRequest request) {
        Product product = getProduct(id);
        product.update(request.name(), request.price());
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found: " + id);
        }
        repository.deleteById(id);
    }

    private Product getProduct(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getPrice());
    }
}
