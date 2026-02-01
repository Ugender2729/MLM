package com.example.demo.controller;

import com.example.demo.dto.ProductDTO;
import com.example.demo.dto.ProductRequest;
import com.example.demo.entity.Users;
import com.example.demo.entity.enums.Role;
import com.example.demo.service.ProductService;
import com.example.demo.service.UserService;
import com.example.demo.util.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173", "https://admin-mlm-production.up.railway.app", "https://asmlmbackend-production.up.railway.app", "https://admin-mlm.netlify.app", "https://asmlm-production.up.railway.app", "https://cqwealth.up.railway.app", "capacitor://localhost", "ionic://localhost"})
@RequiredArgsConstructor
@Tag(name = "Product APIs", description = "Manage products for ecommerce app with RBAC")
@SuppressWarnings("unchecked")
public class ProductController {

    private final ProductService productService;
    private final UserService userService;
    private final JwtService jwtService;
    
    @Autowired(required = false)
    private Cloudinary cloudinary;

    // Resolve and prepare upload directory with fallback
    private Path resolveUploadDir() throws IOException {
        String uploadDirEnv = System.getenv("PRODUCT_UPLOAD_DIR");
        Path primary = (uploadDirEnv != null && !uploadDirEnv.isBlank())
                ? Paths.get(uploadDirEnv)
                : Paths.get("uploads", "products");
        try {
            Files.createDirectories(primary);
            return primary;
        } catch (IOException e) {
            System.err.println("❌ Primary upload dir not writable: " + primary.toAbsolutePath() + ": " + e.getMessage());
            Path fallback = Paths.get("uploads", "products");
            Files.createDirectories(fallback);
            return fallback;
        }
    }

    // ✅ Create a new product (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @Operation(summary = "Create a new product (Admin only)")
    public ResponseEntity<?> createProduct(
            @RequestBody ProductRequest request,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            System.out.println("🆕 Creating new product: " + request.getName());
            System.out.println("📝 Request data: " + request.toString());
            
            Users user = getUserFromToken(authHeader);
            System.out.println("👤 User from token: " + (user != null ? user.getName() + " (Role: " + user.getRole() + ")" : "NULL"));
            
            checkAdmin(user);
            System.out.println("✅ Admin check passed");
            
            ProductDTO createdProduct = productService.createProduct(request);
            System.out.println("✅ Product created successfully: " + createdProduct.getName());
            
            return ResponseEntity.ok(createdProduct);
        } catch (RuntimeException e) {
            System.err.println("❌ Product creation error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.<String, String>of(
                "error", "Product creation failed: " + e.getMessage(),
                "timestamp", java.time.LocalDateTime.now().toString()
            ));
        } catch (Exception e) {
            System.err.println("❌ Unexpected error during product creation: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                "error", "Internal server error: " + e.getMessage(),
                "timestamp", java.time.LocalDateTime.now().toString()
            ));
        }
    }

    // ✅ Health check endpoint
    @GetMapping("/health")
    @Operation(summary = "Health check for products API")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        try {
            System.out.println("🏥 Products API health check...");
            Map<String, Object> response = new HashMap<>();
            response.put("status", "healthy");
            response.put("service", "products-api");
            response.put("timestamp", java.time.LocalDateTime.now().toString());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("❌ Health check failed: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // ✅ Test endpoint to verify products API is working
    @GetMapping("/test")
    @Operation(summary = "Test products endpoint")
    public ResponseEntity<Map<String, Object>> testProductsEndpoint() {
        try {
            System.out.println("🧪 Testing products endpoint...");
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Products endpoint is working");
            response.put("timestamp", java.time.LocalDateTime.now().toString());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("❌ Error in test endpoint: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ✅ Get all active products (all users)
    @GetMapping
    @Operation(summary = "Get all active products")
    public ResponseEntity<List<ProductDTO>> getAllActiveProducts() {
        try {
            System.out.println("🛍️ Fetching all active products...");
            List<ProductDTO> products = productService.getAllActiveProducts();
            System.out.println("✅ Found " + products.size() + " active products");
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            System.err.println("❌ Error fetching products: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(List.of());
        }
    }

    // ✅ Get product by ID (all users)
    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    // ✅ Update product (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    @Operation(summary = "Update product (Admin only)")
    public ResponseEntity<?> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductRequest request,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            System.out.println("🔄 Updating product ID: " + id);
            System.out.println("📝 Request data: " + request.toString());
            
            Users user = getUserFromToken(authHeader);
            System.out.println("👤 User from token: " + (user != null ? user.getName() + " (Role: " + user.getRole() + ")" : "NULL"));
            
            checkAdmin(user);
            System.out.println("✅ Admin check passed");
            
            ProductDTO updatedProduct = productService.updateProduct(id, request);
            System.out.println("✅ Product updated successfully: " + updatedProduct.getName());
            
            return ResponseEntity.ok(updatedProduct);
        } catch (RuntimeException e) {
            System.err.println("❌ Product update error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                "error", "Product update failed: " + e.getMessage(),
                "timestamp", java.time.LocalDateTime.now().toString()
            ));
        } catch (Exception e) {
            System.err.println("❌ Unexpected error during product update: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                "error", "Internal server error: " + e.getMessage(),
                "timestamp", java.time.LocalDateTime.now().toString()
            ));
        }
    }

    // ✅ Delete product (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product (Admin only)")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader
    ) {
        Users user = getUserFromToken(authHeader);
        checkAdmin(user);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // 🔹 Helper: extract user from JWT token
    private Users getUserFromToken(String authHeader) {
        try {
            System.out.println("🔑 Processing auth header: " + (authHeader != null ? authHeader.substring(0, Math.min(20, authHeader.length())) + "..." : "NULL"));
            
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new RuntimeException("Missing or invalid Authorization header");
            }
            
            String token = authHeader.replace("Bearer ", "");
            System.out.println("🔑 Token: " + token.substring(0, Math.min(20, token.length())) + "...");
            
            Map<String, Object> claims = jwtService.decodeToken(token);
            System.out.println("🔑 Claims: " + claims);
            
            Long userId = Long.valueOf(claims.get("id").toString());
            System.out.println("🔑 User ID from token: " + userId);
            
            Users user = userService.getUserById(userId);
            System.out.println("🔑 User found: " + (user != null ? user.getName() + " (Role: " + user.getRole() + ")" : "NULL"));
            
            return user;
        } catch (Exception e) {
            System.err.println("❌ Error in getUserFromToken: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to extract user from token: " + e.getMessage());
        }
    }

    // 🔹 Helper: check if user is ADMIN
    private void checkAdmin(Users user) {
        try {
            System.out.println("🔐 Checking admin role for user: " + (user != null ? user.getName() : "NULL"));
            System.out.println("🔐 User role: " + (user != null ? user.getRole() : "NULL"));
            
            if (user == null) {
                throw new RuntimeException("User is null");
            }
            
            if (user.getRole() != Role.ADMIN) {
                throw new RuntimeException("Access denied: User role is " + user.getRole() + ", but ADMIN required");
            }
            
            System.out.println("✅ Admin role check passed");
        } catch (Exception e) {
            System.err.println("❌ Admin check failed: " + e.getMessage());
            throw e;
        }
    }

    // ✅ Upload product image to Cloudinary (Admin only)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/upload-image-cloud")
    @Operation(summary = "Upload product image to cloud storage (Admin only)")
    public ResponseEntity<?> uploadProductImageToCloud(
            @RequestParam("image") MultipartFile file,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            System.out.println("☁️ Uploading product image to cloud storage: " + file.getOriginalFilename());
            
            Users user = getUserFromToken(authHeader);
            checkAdmin(user);
            
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Image file is required"));
            }
            
            // Check file size (max 10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest().body(Map.of("error", "Image size must be less than 10MB"));
            }
            
            // Check file type
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().body(Map.of("error", "File must be an image"));
            }
            
            if (cloudinary == null) {
                return ResponseEntity.status(500).body(Map.of(
                    "error", "Cloud storage not configured. Please contact administrator."
                ));
            }
            
            // Upload to Cloudinary
            Map<String, Object> uploadParams = ObjectUtils.asMap(
                "folder", "mlm-products",
                "public_id", "product-" + System.currentTimeMillis(),
                "transformation", "w_400,h_400,c_fill,f_auto,q_auto"
            );
            
            Map<?, ?> uploadResult = cloudinary.uploader().upload(
                file.getBytes(), 
                uploadParams
            );
            
            String imageUrl = (String) uploadResult.get("secure_url");
            String publicId = (String) uploadResult.get("public_id");
            
            System.out.println("✅ Image uploaded to cloud successfully: " + imageUrl);
            
            return ResponseEntity.ok(Map.of(
                "message", "Image uploaded successfully",
                "imageUrl", imageUrl,
                "publicId", publicId,
                "originalName", file.getOriginalFilename(),
                "size", file.getSize(),
                "storageType", "cloud"
            ));
            
        } catch (Exception e) {
            System.err.println("❌ Cloud upload error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                "error", "Failed to upload image to cloud: " + e.getMessage()
            ));
        }
    }

    // ✅ Upload product image (Admin only) - Legacy local storage
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/upload-image")
    @Operation(summary = "Upload product image (Admin only)")
    public ResponseEntity<?> uploadProductImage(
            @RequestParam("image") MultipartFile file,
            @RequestHeader("Authorization") String authHeader
    ) {
        try {
            System.out.println("📷 Uploading product image: " + file.getOriginalFilename());
            System.out.println("📷 File size: " + file.getSize() + " bytes");
            System.out.println("📷 Content type: " + file.getContentType());
            System.out.println("📷 File name: " + file.getName());
            System.out.println("📷 Original filename: " + file.getOriginalFilename());
            
            Users user = getUserFromToken(authHeader);
            checkAdmin(user);
            
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Image file is required"));
            }
            
            // Check file type - support all common image formats
            String contentType = file.getContentType();
            String originalFilename = file.getOriginalFilename();
            
            // List of supported image formats
            String[] supportedTypes = {
                "image/jpeg", "image/jpg", "image/png", "image/gif", 
                "image/webp", "image/bmp", "image/svg+xml", "image/tiff"
            };
            
            boolean isValidType = false;
            if (contentType != null) {
                for (String type : supportedTypes) {
                    if (contentType.equalsIgnoreCase(type)) {
                        isValidType = true;
                        break;
                    }
                }
            }
            
            // Also check file extension as fallback
            if (!isValidType && originalFilename != null) {
                String lowerFilename = originalFilename.toLowerCase();
                if (lowerFilename.endsWith(".jpg") || lowerFilename.endsWith(".jpeg") || 
                    lowerFilename.endsWith(".png") || lowerFilename.endsWith(".gif") || 
                    lowerFilename.endsWith(".webp") || lowerFilename.endsWith(".bmp") || 
                    lowerFilename.endsWith(".svg") || lowerFilename.endsWith(".tiff")) {
                    isValidType = true;
                }
            }
            
            if (!isValidType) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Unsupported file type. Supported formats: JPG, JPEG, PNG, GIF, WebP, BMP, SVG, TIFF",
                    "receivedType", contentType != null ? contentType : "unknown",
                    "filename", originalFilename != null ? originalFilename : "unknown"
                ));
            }
            
            // Check file size (max 5MB)
            if (file.getSize() > 5 * 1024 * 1024) {
                return ResponseEntity.badRequest().body(Map.of("error", "Image size must be less than 5MB"));
            }
            
            // Generate unique filename
            String fileExtension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                : ".jpg";
            String uniqueFilename = UUID.randomUUID().toString() + fileExtension;
            
            // Create uploads directory (supports Railway volume via env) with fallback
            Path uploadDir = resolveUploadDir();
            
            // Save file
            Path filePath = uploadDir.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // Generate accessible URL using the image serving endpoint
            String imageUrl = "/api/products/image/" + uniqueFilename;
            
            System.out.println("✅ Image uploaded successfully to: " + uploadDir.toAbsolutePath());
            System.out.println("✅ Public URL: " + imageUrl);
            
            return ResponseEntity.ok(Map.of(
                "message", "Image uploaded successfully",
                "imageUrl", imageUrl,
                "filename", uniqueFilename,
                "originalName", originalFilename,
                "size", file.getSize()
            ));
            
        } catch (IOException e) {
            System.err.println("❌ File upload error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Failed to upload image",
                    "details", e.getMessage()
            ));
        } catch (Exception e) {
            System.err.println("❌ Unexpected error during image upload: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                    "error", "Internal server error",
                    "details", e.getMessage()
            ));
        }
    }

    // ✅ Fix product images (Admin only) - One-time migration endpoint
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/fix-images")
    @Operation(summary = "Fix product images with reliable URLs (Admin only)")
    public ResponseEntity<?> fixProductImages(@RequestHeader("Authorization") String authHeader) {
        try {
            System.out.println("🔧 Starting product image fix process...");
            
            Users user = getUserFromToken(authHeader);
            checkAdmin(user);
            
            // Get all active products
            List<ProductDTO> products = productService.getAllActiveProducts();
            System.out.println("📦 Found " + products.size() + " products to check");
            
            int fixedCount = 0;
            for (ProductDTO product : products) {
                String currentImageUrl = product.getImageUrl();
                
                // Check if image URL is broken (Railway ephemeral storage URLs)
                boolean needsFix = currentImageUrl == null || 
                                 currentImageUrl.isEmpty() ||
                                 currentImageUrl.startsWith("/api/products/image/") ||
                                 currentImageUrl.startsWith("/uploads/");
                
                if (needsFix) {
                    String newImageUrl = getReliableImageUrl(product.getName(), product.getCategory());
                    
                    // Update the product
                    ProductRequest updateRequest = ProductRequest.builder()
                            .name(product.getName())
                            .description(product.getDescription())
                            .category(product.getCategory())
                            .price(product.getPrice())
                            .stockQuantity(product.getStockQuantity())
                            .imageUrl(newImageUrl)
                            .build();
                    
                    productService.updateProduct(product.getId(), updateRequest);
                    fixedCount++;
                    
                    System.out.println("✅ Fixed image for: " + product.getName() + " -> " + newImageUrl);
                }
            }
            
            System.out.println("🎉 Image fix process completed. Fixed " + fixedCount + " products.");
            
            return ResponseEntity.ok(Map.of(
                "message", "Product images fixed successfully",
                "fixedCount", fixedCount,
                "totalProducts", products.size(),
                "timestamp", java.time.LocalDateTime.now().toString()
            ));
            
        } catch (Exception e) {
            System.err.println("❌ Error fixing product images: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                "error", "Failed to fix product images: " + e.getMessage(),
                "timestamp", java.time.LocalDateTime.now().toString()
            ));
        }
    }
    
    // Helper method to get reliable image URL based on product name and category
    private String getReliableImageUrl(String productName, String category) {
        // Exact name matches
        switch (productName) {
            case "Watch":
                return "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
            case "Camelq Cap":
                return "https://images.unsplash.com/photo-1588850561407-ed78c282e89b?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
            case "Camelq Bag":
                return "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
            case "Camelq Diary":
                return "https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
            case "Growth Package":
                return "https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
            case "Eliteeeee Package":
                return "https://images.unsplash.com/photo-1460925895917-afdab827c52f?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
            case "Starter Package":
                return "https://images.unsplash.com/photo-1560472354-b33ff0c44a43?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
        }
        
        // Category-based fallbacks
        if (category != null) {
            switch (category.toLowerCase()) {
                case "electronics":
                    return "https://images.unsplash.com/photo-1498049794561-7780e7231661?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
                case "accessories":
                    return "https://images.unsplash.com/photo-1441986300917-64674bd600d8?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
                case "clothing":
                    return "https://images.unsplash.com/photo-1441984904996-e0b6ba687e04?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
                case "home":
                    return "https://images.unsplash.com/photo-1586023492125-27b2c045efd7?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
                case "beauty":
                    return "https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
            }
        }
        
        // Name-based partial matches
        String name = productName.toLowerCase();
        if (name.contains("watch") || name.contains("smartwatch")) {
            return "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
        }
        if (name.contains("cap") || name.contains("hat")) {
            return "https://images.unsplash.com/photo-1588850561407-ed78c282e89b?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
        }
        if (name.contains("bag") || name.contains("backpack")) {
            return "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
        }
        if (name.contains("diary") || name.contains("notebook")) {
            return "https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
        }
        if (name.contains("package") || name.contains("bundle")) {
            return "https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
        }
        
        // Ultimate fallback
        return "https://images.unsplash.com/photo-1560472354-b33ff0c44a43?w=400&h=400&fit=crop&crop=center&auto=format&q=80";
    }

    // ✅ Serve product image (Public endpoint)
    @GetMapping("/image/{filename}")
    @Operation(summary = "Serve product image")
    public ResponseEntity<?> serveProductImage(@PathVariable String filename) {
        try {
            System.out.println("📷 Serving image: " + filename);
            
            // Security check - prevent directory traversal
            if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid filename"));
            }
            
            // Try primary then fallback path to locate the image
            String uploadDirEnv = System.getenv("PRODUCT_UPLOAD_DIR");
            Path primary = (uploadDirEnv != null && !uploadDirEnv.isBlank())
                    ? Paths.get(uploadDirEnv)
                    : Paths.get("uploads", "products");
            Path imagePath = primary.resolve(filename);
            if (!Files.exists(imagePath)) {
                Path fallback = Paths.get("uploads", "products");
                Path alt = fallback.resolve(filename);
                if (Files.exists(alt)) {
                    imagePath = alt;
                }
            }
            
            if (!Files.exists(imagePath)) {
                System.out.println("❌ Image not found: " + imagePath.toAbsolutePath());
                return ResponseEntity.notFound().build();
            }
            
            byte[] imageBytes = Files.readAllBytes(imagePath);
            String contentType = Files.probeContentType(imagePath);
            
            if (contentType == null) {
                // Fallback content type based on file extension
                String lowerFilename = filename.toLowerCase();
                if (lowerFilename.endsWith(".jpg") || lowerFilename.endsWith(".jpeg")) {
                    contentType = "image/jpeg";
                } else if (lowerFilename.endsWith(".png")) {
                    contentType = "image/png";
                } else if (lowerFilename.endsWith(".gif")) {
                    contentType = "image/gif";
                } else if (lowerFilename.endsWith(".webp")) {
                    contentType = "image/webp";
                } else {
                    contentType = "application/octet-stream";
                }
            }
            
            System.out.println("✅ Serving image: " + filename + " (Content-Type: " + contentType + ")");
            
            return ResponseEntity.ok()
                    .contentType(org.springframework.http.MediaType.parseMediaType(contentType))
                    .body(imageBytes);
                    
        } catch (Exception e) {
            System.err.println("❌ Error serving image: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", "Failed to serve image: " + e.getMessage()));
        }
    }
}
