package com.example.onlineorder.service;

import com.example.onlineorder.entity.Product;
import com.example.onlineorder.exception.NotFoundException;
import com.example.onlineorder.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    public Product getProductById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found with id " + id));
    }

    public Product createProduct(Product product) {
        return repository.save(product);
    }

    public Product updateProduct(Integer id, Product updatedProduct) {
        Product existing = getProductById(id);
        existing.setName(updatedProduct.getName());
        existing.setBasePrice(updatedProduct.getBasePrice());
        return repository.save(existing);
    }

    public void deleteProduct(Integer id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Product not found with id " + id);
        }
        repository.deleteById(id);
    }
}
