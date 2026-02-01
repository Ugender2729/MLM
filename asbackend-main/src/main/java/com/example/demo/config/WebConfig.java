package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve uploaded images from the uploads directory
        Path uploadPath = Paths.get("uploads");
        String uploadPathStr = uploadPath.toFile().getAbsolutePath();
        
        // Configure static resource handler for uploaded files
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPathStr + "/")
                .setCachePeriod(3600) // Cache for 1 hour
                .resourceChain(true); // Enable resource chain for better performance
                
        System.out.println("📁 Static resource handler configured for: " + uploadPathStr);
        System.out.println("📁 Upload path exists: " + uploadPath.toFile().exists());
        System.out.println("📁 Upload path is directory: " + uploadPath.toFile().isDirectory());
        
        // Also serve static resources from classpath for fallback
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(3600);
    }
}
