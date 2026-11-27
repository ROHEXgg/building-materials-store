package com.store.catalog;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> findAll() {
        return repository.findAll();
    }

    public Optional<Product> findById(Long id) {
        return repository.findById(id);
    }

    public Product create(Product product) {
        product.setId(null);
        return repository.save(product);
    }

    public Optional<Product> update(Long id, Product product) {
        if (!repository.existsById(id)) {
            return Optional.empty();
        }
        product.setId(id);
        return Optional.of(repository.save(product));
    }

    public boolean delete(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
