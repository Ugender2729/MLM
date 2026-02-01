package com.example.demo.controller;

import com.example.demo.entity.TermsAndConditions;
import com.example.demo.service.TermsAndConditionsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/terms")
@Tag(name = "Terms & Conditions", description = "Terms and Privacy Policy API")
public class TermsAndConditionsController {
    
    @Autowired
    private TermsAndConditionsService termsService;
    
    /**
     * Get active Terms & Conditions (Public - No auth required)
     */
    @Operation(summary = "Get active Terms & Conditions")
    @GetMapping("/active/terms")
    public ResponseEntity<?> getActiveTerms() {
        return termsService.getActiveTerms("TERMS")
                .map(terms -> ResponseEntity.ok(convertToMap(terms)))
                .orElse(ResponseEntity.ok(Collections.singletonMap("message", "No terms found")));
    }
    
    /**
     * Get active Privacy Policy (Public - No auth required)
     */
    @Operation(summary = "Get active Privacy Policy")
    @GetMapping("/active/privacy")
    public ResponseEntity<?> getActivePrivacy() {
        return termsService.getActiveTerms("PRIVACY")
                .map(privacy -> ResponseEntity.ok(convertToMap(privacy)))
                .orElse(ResponseEntity.ok(Collections.singletonMap("message", "No privacy policy found")));
    }
    
    /**
     * Get all active terms and privacy (Public - No auth required)
     */
    @Operation(summary = "Get all active terms and privacy policies")
    @GetMapping("/active/all")
    public ResponseEntity<?> getAllActiveTerms() {
        List<TermsAndConditions> allTerms = termsService.getAllActiveTerms();
        Map<String, Object> response = new HashMap<>();
        
        for (TermsAndConditions terms : allTerms) {
            if (terms.getType().equals("TERMS")) {
                response.put("terms", convertToMap(terms));
            } else if (terms.getType().equals("PRIVACY")) {
                response.put("privacy", convertToMap(terms));
            }
        }
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get all versions of terms (Admin only)
     */
    @Operation(summary = "Get all versions of specific type (Admin)")
    @GetMapping("/versions/{type}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllVersions(@PathVariable String type) {
        List<TermsAndConditions> versions = termsService.getAllVersions(type.toUpperCase());
        return ResponseEntity.ok(versions);
    }
    
    /**
     * Create or update terms (Admin only)
     */
    @Operation(summary = "Create or update terms (Admin)")
    @PostMapping("/admin/update")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateTerms(@RequestBody Map<String, String> request,
                                         @RequestHeader("User-Id") Long adminId) {
        try {
            String type = request.get("type"); // "TERMS" or "PRIVACY"
            String title = request.get("title");
            String content = request.get("content");
            String version = request.get("version");
            
            if (type == null || content == null) {
                return ResponseEntity.badRequest()
                        .body(Collections.singletonMap("error", "Type and content are required"));
            }
            
            TermsAndConditions terms = new TermsAndConditions();
            terms.setType(type.toUpperCase());
            terms.setTitle(title != null ? title : (type.equals("TERMS") ? "Terms & Conditions" : "Privacy Policy"));
            terms.setContent(content);
            terms.setVersion(version != null ? version : "1.0");
            
            TermsAndConditions saved = termsService.createOrUpdateTerms(terms, adminId);
            
            return ResponseEntity.ok(Map.of(
                    "message", "Terms updated successfully",
                    "data", convertToMap(saved)
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", e.getMessage()));
        }
    }
    
    /**
     * Get specific terms by ID (Admin only)
     */
    @Operation(summary = "Get terms by ID (Admin)")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getTermsById(@PathVariable Long id) {
        return termsService.getTermsById(id)
                .map(terms -> ResponseEntity.ok(convertToMap(terms)))
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Initialize default terms (Admin only - one-time setup)
     */
    @Operation(summary = "Initialize default terms (Admin)")
    @PostMapping("/admin/initialize")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> initializeDefaultTerms() {
        try {
            termsService.initializeDefaultTerms();
            return ResponseEntity.ok(Collections.singletonMap("message", "Default terms initialized successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Collections.singletonMap("error", e.getMessage()));
        }
    }
    
    /**
     * Helper method to convert entity to map
     */
    private Map<String, Object> convertToMap(TermsAndConditions terms) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", terms.getId());
        map.put("type", terms.getType());
        map.put("title", terms.getTitle());
        map.put("content", terms.getContent());
        map.put("version", terms.getVersion());
        map.put("isActive", terms.getIsActive());
        map.put("updatedAt", terms.getUpdatedAt());
        return map;
    }
}

