package com.example.demo.controller;

import com.example.demo.dto.TierDTO;
import com.example.demo.entity.Level;
import com.example.demo.entity.Tier;
import com.example.demo.repository.LevelRepository;
import com.example.demo.repository.TierRepository;
import com.example.demo.service.TierService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tiers")
@RequiredArgsConstructor
public class TierController {

    private final TierService tierService;
    private final TierRepository tierRepository;
    private final LevelRepository levelRepository;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create Tier")
    public ResponseEntity<TierDTO> createTier(@RequestBody TierDTO dto) {
        return ResponseEntity.ok(tierService.createTier(dto));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    @Operation(summary = "Get All Tiers")
    public ResponseEntity<List<TierDTO>> getAllTiers() {
        return ResponseEntity.ok(tierService.getAllTiers());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    @Operation(summary = "Get Tier by ID")
    public ResponseEntity<TierDTO> getTier(@PathVariable Long id) {
        return ResponseEntity.ok(tierService.getTier(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update Tier")
    public ResponseEntity<TierDTO> updateTier(@PathVariable Long id, @RequestBody TierDTO dto) {
        return ResponseEntity.ok(tierService.updateTier(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete Tier")
    public ResponseEntity<Void> deleteTier(@PathVariable Long id) {
        tierService.deleteTier(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/structure")
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER')")
    @Operation(summary = "Get Tier Structure with Levels", 
               description = "Get all tiers with their levels and required referrals for progress calculation")
    public ResponseEntity<List<Map<String, Object>>> getTierStructure() {
        try {
            System.out.println("🔍 Fetching tier structure for mobile app...");
            
            List<Tier> tiers = tierRepository.findAll();
            List<Map<String, Object>> tierStructure = new ArrayList<>();
            
            for (Tier tier : tiers) {
                Map<String, Object> tierData = new HashMap<>();
                tierData.put("id", tier.getTierId());
                tierData.put("name", tier.getName());
                tierData.put("description", tier.getDescription());
                
                // Get all levels for this tier
                List<Level> levels = levelRepository.findByTierOrderByLevelNumberAsc(tier);
                
                List<Map<String, Object>> levelList = levels.stream()
                    .map(level -> {
                        Map<String, Object> levelMap = new HashMap<>();
                        levelMap.put("levelId", level.getLevelId());
                        levelMap.put("levelNumber", level.getLevelNumber());
                        levelMap.put("requiredReferrals", level.getRequiredReferrals());
                        return levelMap;
                    })
                    .collect(Collectors.toList());
                
                tierData.put("levels", levelList);
                tierStructure.add(tierData);
            }
            
            System.out.println("✅ Tier structure retrieved successfully: " + tierStructure.size() + " tiers");
            return ResponseEntity.ok(tierStructure);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching tier structure: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(new ArrayList<>());
        }
    }

}
