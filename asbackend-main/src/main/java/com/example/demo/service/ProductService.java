package com.example.demo.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.example.demo.dto.ProductDTO;
import com.example.demo.dto.ProductRequest;
import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public ProductDTO createProduct(ProductRequest request) {
        try {
            System.out.println("🔧 ProductService: Creating product - " + request.getName());
            
            // Validate request
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                throw new IllegalArgumentException("Product name cannot be null or empty");
            }
            if (request.getPrice() == null || request.getPrice().compareTo(java.math.BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Product price must be provided and non-negative");
            }
            if (request.getStockQuantity() == null || request.getStockQuantity() < 0) {
                throw new IllegalArgumentException("Stock quantity must be provided and non-negative");
            }
            
            Product product = Product.builder()
                    .name(request.getName().trim())
                    .description(request.getDescription())
                    .category(request.getCategory())
                    .price(request.getPrice())
                    .stockQuantity(request.getStockQuantity())
                    .isActive(true)
                    .imageUrl(request.getImageUrl())
                    .build();

            System.out.println("🔧 ProductService: Saving product to database...");
            Product savedProduct = productRepository.save(product);
            System.out.println("✅ ProductService: Product saved successfully with ID: " + savedProduct.getId());
            
            return toDTO(savedProduct);
        } catch (Exception e) {
            System.err.println("❌ ProductService: Error creating product: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to create product: " + e.getMessage(), e);
        }
    }

    public List<ProductDTO> getAllActiveProducts() {
        return productRepository.findByIsActiveTrue().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public ProductDTO getProductById(Long id) {
        return productRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public ProductDTO updateProduct(Long id, ProductRequest request) {
        try {
            System.out.println("🔄 ProductService: Updating product ID: " + id);
            System.out.println("📝 Request data: " + request.toString());
            
            Product product = productRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            // Validate request with detailed logging
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                System.err.println("❌ Validation failed: Product name cannot be null or empty");
                throw new IllegalArgumentException("Product name cannot be null or empty");
            }
            if (request.getPrice() == null) {
                System.err.println("❌ Validation failed: Product price is null");
                throw new IllegalArgumentException("Product price must be provided");
            }
            if (request.getStockQuantity() == null) {
                System.err.println("❌ Validation failed: Stock quantity is null");
                throw new IllegalArgumentException("Stock quantity must be provided");
            }

            product.setName(request.getName().trim());
            product.setDescription(request.getDescription());
            product.setCategory(request.getCategory());
            product.setPrice(request.getPrice());
            product.setStockQuantity(request.getStockQuantity());
            product.setImageUrl(request.getImageUrl());

            System.out.println("🔧 ProductService: Saving updated product...");
            Product savedProduct = productRepository.save(product);
            System.out.println("✅ ProductService: Product updated successfully with ID: " + savedProduct.getId());
            
            return toDTO(savedProduct);
        } catch (Exception e) {
            System.err.println("❌ ProductService: Error updating product: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to update product: " + e.getMessage(), e);
        }
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    private ProductDTO toDTO(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .category(product.getCategory())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .isActive(product.getIsActive())
                .imageUrl(product.getImageUrl())
                .build();
    }
}

