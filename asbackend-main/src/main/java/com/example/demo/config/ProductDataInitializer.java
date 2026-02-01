package com.example.demo.config;

import com.example.demo.entity.Product;
import com.example.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class ProductDataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        // Check if products already exist
        if (productRepository.count() == 0) {
            createInitialProducts();
        }
    }

    private void createInitialProducts() {
        // Product 1: Basic Package
        Product product1 = Product.builder()
                .name("Premium Pen")
                .description("Crafted with a sleek metallic finish, this premium pen offers a smooth writing experience that defines class and confidence. Perfect for professionals who believe every signature should make an impression")
                .category("Accessories")
                .price(new BigDecimal("250.00"))
                .stockQuantity(250)
                .isActive(true)
                .imageUrl("https://res.cloudinary.com/dbwdqllsa/image/upload/v1760806501/mlm-products/Premium-Pen-1760806499541.jpg")
                .costPrice(new BigDecimal("200.00"))
                .commissionRate(new BigDecimal("0.20"))
                .build();

        // Product 2: Growth Package
        Product product2 = Product.builder()
                .name("Cap")
                .description("Stylish and comfortable, this premium cotton cap comes with an adjustable strap and breathable fabric. Designed for achievers who wear their success with pride — wherever they go.")
                .category("Accessories")
                .price(new BigDecimal("250.00"))
                .stockQuantity(50)
                .isActive(true)
                .imageUrl("https://res.cloudinary.com/dbwdqllsa/image/upload/v1760637574/mlm-products/Camelq-Cap-1760637572548.jpg")
                .costPrice(new BigDecimal("200.00"))
                .commissionRate(new BigDecimal("0.20"))
                .build();

        // Product 3: Success Package
        Product product3 = Product.builder()
                .name("Insulated water bottle")
                .description("A double-wall stainless steel bottle that keeps your drink hot or cold for hours. With a sleek matte finish and leak-proof design, it’s built to match your on-the-go lifestyle — refreshment in style.")
                .category("Home & Garden")
                .price(new BigDecimal("250.00"))
                .stockQuantity(100)
                .isActive(true)
                .imageUrl("https://res.cloudinary.com/dbwdqllsa/image/upload/v1760806105/mlm-products/Camelq-Bag-1760806100541.png")
                .costPrice(new BigDecimal("200.00"))
                .commissionRate(new BigDecimal("0.20"))
                .build();

        // Product 4: Elite Package
        Product product4 = Product.builder()
                .name("Camelq Diary")
                .description("A diary is the silent friend that listens to every word your heart can’t say aloud.")
                .category("Accessories")
                .price(new BigDecimal("250.00"))
                .stockQuantity(100)
                .isActive(true)
                .imageUrl("https://res.cloudinary.com/dbwdqllsa/image/upload/v1760637291/mlm-products/Camelq-Diary-1760637286648.jpg")
                .costPrice(new BigDecimal("200.00"))
                .commissionRate(new BigDecimal("0.20"))
                .build();

        productRepository.save(product1);
        productRepository.save(product2);
        productRepository.save(product3);
        productRepository.save(product4);

        System.out.println("✅ Initial 4 products created successfully!");
    }
}


