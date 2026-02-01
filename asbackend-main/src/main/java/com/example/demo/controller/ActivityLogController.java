package com.example.demo.controller;

import com.example.demo.entity.ActivityLog;
import com.example.demo.service.ActivityLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activity-logs")
@RequiredArgsConstructor
@Tag(name = "Activity Logs", description = "System activity logging and audit trail management")
public class ActivityLogController {
    
    private final ActivityLogService activityLogService;
    
    @Operation(summary = "Get activity logs with filters", description = "Retrieve activity logs with optional filtering")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getActivityLogs(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long adminId,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            System.out.println("🔍 Fetching activity logs with filters...");
            
            Page<ActivityLog> logs = activityLogService.getActivityLogs(
                userId, adminId, actionType, category, severity, startDate, endDate, searchTerm, page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("logs", logs.getContent());
            response.put("totalElements", logs.getTotalElements());
            response.put("totalPages", logs.getTotalPages());
            response.put("currentPage", logs.getNumber());
            response.put("size", logs.getSize());
            response.put("hasNext", logs.hasNext());
            response.put("hasPrevious", logs.hasPrevious());
            
            System.out.println("✅ Found " + logs.getTotalElements() + " activity logs");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching activity logs: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch activity logs: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get recent activity", description = "Get recent activity logs for dashboard")
    @GetMapping("/recent")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getRecentActivity(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            System.out.println("📊 Fetching recent activity logs...");
            
            Page<ActivityLog> logs = activityLogService.getRecentActivity(page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("logs", logs.getContent());
            response.put("totalElements", logs.getTotalElements());
            
            System.out.println("✅ Found " + logs.getTotalElements() + " recent activity logs");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching recent activity: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch recent activity: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get activity statistics", description = "Get activity statistics and counts")
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getActivityStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        try {
            System.out.println("📈 Fetching activity statistics...");
            
            Map<String, Object> stats = activityLogService.getActivityStatistics(startDate, endDate);
            Map<String, Long> actionTypeCounts = activityLogService.getActivityCountsByActionType();
            Map<String, Long> categoryCounts = activityLogService.getActivityCountsByCategory();
            Map<String, Long> severityCounts = activityLogService.getActivityCountsBySeverity();
            
            Map<String, Object> response = new HashMap<>();
            response.put("overview", stats);
            response.put("actionTypeCounts", actionTypeCounts);
            response.put("categoryCounts", categoryCounts);
            response.put("severityCounts", severityCounts);
            
            System.out.println("✅ Activity statistics calculated");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching activity statistics: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch activity statistics: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get logs by IP address", description = "Get activity logs for a specific IP address (security monitoring)")
    @GetMapping("/by-ip/{ipAddress}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getLogsByIpAddress(@PathVariable String ipAddress) {
        try {
            System.out.println("🔍 Fetching logs for IP: " + ipAddress);
            
            List<ActivityLog> logs = activityLogService.getLogsByIpAddress(ipAddress);
            
            Map<String, Object> response = new HashMap<>();
            response.put("logs", logs);
            response.put("count", logs.size());
            response.put("ipAddress", ipAddress);
            
            System.out.println("✅ Found " + logs.size() + " logs for IP: " + ipAddress);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching logs by IP: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch logs by IP: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Get logs by session ID", description = "Get activity logs for a specific session")
    @GetMapping("/by-session/{sessionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getLogsBySessionId(@PathVariable String sessionId) {
        try {
            System.out.println("🔍 Fetching logs for session: " + sessionId);
            
            List<ActivityLog> logs = activityLogService.getLogsBySessionId(sessionId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("logs", logs);
            response.put("count", logs.size());
            response.put("sessionId", sessionId);
            
            System.out.println("✅ Found " + logs.size() + " logs for session: " + sessionId);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("❌ Error fetching logs by session: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to fetch logs by session: " + e.getMessage()));
        }
    }
    
    @Operation(summary = "Log an activity", description = "Manually log an activity (for testing or special cases)")
    @PostMapping("/log")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> logActivity(
            @RequestBody Map<String, Object> request,
            HttpServletRequest httpRequest) {
        try {
            System.out.println("📝 Logging manual activity...");
            
            Long userId = request.get("userId") != null ? Long.valueOf(request.get("userId").toString()) : null;
            Long adminId = request.get("adminId") != null ? Long.valueOf(request.get("adminId").toString()) : null;
            String actionType = (String) request.get("actionType");
            String entityType = (String) request.get("entityType");
            Long entityId = request.get("entityId") != null ? Long.valueOf(request.get("entityId").toString()) : null;
            String description = (String) request.get("description");
            String oldValues = (String) request.get("oldValues");
            String newValues = (String) request.get("newValues");
            
            ActivityLog log = activityLogService.logActivity(
                userId, adminId, actionType, entityType, entityId, description, oldValues, newValues, httpRequest);
            
            if (log != null) {
                System.out.println("✅ Activity logged successfully: " + log.getId());
                return ResponseEntity.ok(Map.of(
                    "message", "Activity logged successfully",
                    "logId", log.getId(),
                    "log", log
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Failed to log activity"));
            }
            
        } catch (Exception e) {
            System.err.println("❌ Error logging activity: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to log activity: " + e.getMessage()));
        }
    }
}
