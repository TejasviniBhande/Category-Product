package com.example.categoryproduct.service;

import com.example.categoryproduct.entity.Category;
import com.example.categoryproduct.entity.Product;
import com.example.categoryproduct.repository.CategoryRepository;
import com.example.categoryproduct.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Transactional
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    // 1. Get all products with pagination
    public Page<Product> getAllProducts(int page) {
        Pageable pageable = PageRequest.of(page, 5, Sort.by("id").ascending());
        return productRepository.findAll(pageable);
    }

    // 2. Create product
    public Product createProduct(Product product) {
        Long categoryId = product.getCategory().getId();
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found with ID: " + categoryId));
        product.setCategory(category);
        return productRepository.save(product);
    }

    // 3. Get product by ID
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));
    }

    // 4. Update product
    public Product updateProduct(Long id, Product updatedProduct) {
        Product product = getProductById(id);
        product.setName(updatedProduct.getName());
        product.setPrice(updatedProduct.getPrice());

        Long newCategoryId = updatedProduct.getCategory().getId();
        Category newCategory = categoryRepository.findById(newCategoryId)
                .orElseThrow(() -> new RuntimeException("Category not found with ID: " + newCategoryId));
        product.setCategory(newCategory);

        return productRepository.save(product);
    }

    // 5. Delete product
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with ID: " + id);
        }
        productRepository.deleteById(id);
    }
}
