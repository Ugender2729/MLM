package com.example.demo.controller;

import com.example.demo.dto.LevelDTO;
import com.example.demo.service.LevelService;
import com.example.demo.service.AdvancedUserProgressService;
import com.example.demo.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/levels")
@RequiredArgsConstructor
public class LevelController {

    private final LevelService levelService;
    private final UserRepository userRepository;
    private final AdvancedUserProgressService advancedUserProgressService;

    @PostMapping
    @Operation(summary = "Create Level")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LevelDTO> createLevel(@RequestBody LevelDTO dto) {
        return ResponseEntity.ok(levelService.createLevel(dto));
    }

    @GetMapping
    @Operation(summary = "Get All Levels")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<List<LevelDTO>> getAllLevels() {
        return ResponseEntity.ok(levelService.getAllLevels());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Level by ID")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<LevelDTO> getLevel(@PathVariable Long id) {
        return ResponseEntity.ok(levelService.getLevel(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update Level")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LevelDTO> updateLevel(@PathVariable Long id, @RequestBody LevelDTO dto) {
        LevelDTO updated = levelService.updateLevel(id, dto);

        // Fire-and-forget recompute to reflect new level configuration across users
        try {
            new Thread(() -> {
                System.out.println("🚀 Async recompute: updating all users after level update id=" + id + "...");
                userRepository.findAll().forEach(user -> {
                    try {
                        advancedUserProgressService.checkAndUpdateUserProgress(user);
                    } catch (Exception ex) {
                        System.err.println("❌ Recompute failed for user " + user.getEmail() + ": " + ex.getMessage());
                    }
                });
                System.out.println("✅ Async recompute completed for all users (level update)");
            }).start();
        } catch (Exception asyncErr) {
            System.err.println("⚠️ Failed to launch async recompute (level update): " + asyncErr.getMessage());
        }

        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Level")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteLevel(@PathVariable Long id) {
        levelService.deleteLevel(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Update Level Properties", description = "Update specific properties of a level (referrals, reward)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LevelDTO> updateLevelProperties(
            @PathVariable Long id, 
            @RequestBody Map<String, Object> updates) {
        LevelDTO updated = levelService.updateLevelProperties(id, updates);

        // Fire-and-forget recompute to reflect new thresholds immediately
        try {
            new Thread(() -> {
                System.out.println("🚀 Async recompute: updating all users after level property change id=" + id + "...");
                userRepository.findAll().forEach(user -> {
                    try {
                        advancedUserProgressService.checkAndUpdateUserProgress(user);
                    } catch (Exception ex) {
                        System.err.println("❌ Recompute failed for user " + user.getEmail() + ": " + ex.getMessage());
                    }
                });
                System.out.println("✅ Async recompute completed for all users (level property change)");
            }).start();
        } catch (Exception asyncErr) {
            System.err.println("⚠️ Failed to launch async recompute (level property change): " + asyncErr.getMessage());
        }

        return ResponseEntity.ok(updated);
    }
}

