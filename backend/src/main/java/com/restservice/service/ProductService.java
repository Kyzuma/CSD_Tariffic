package com.restservice.service;

import org.springframework.stereotype.Service;

import com.restservice.model.Product;
import com.restservice.repository.ProductRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private ProductRepository repo;

    public ProductService(ProductRepository repo){
        this.repo = repo;
    }

    public Product create(String name, Product.Category category){
        return repo.save(new Product(name, category));
    }

    public List<Product> getAll() {
        return repo.findAll();
    }

    public Product getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    public Product update(Long id, String name, Product.Category category) {
        Product product = repo.findById(id).orElse(null);
        if (product != null) {
            product.setName(name);
            product.setCategory(category);
            return repo.save(product);
        }
        return null;
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    public List<Product> findByCategory(Product.Category category) {
        return repo.findAll().stream()
            .filter(p -> p.getCategory() == category)
            .collect(Collectors.toList());
    }
}
