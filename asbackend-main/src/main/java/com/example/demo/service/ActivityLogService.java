package com.example.demo.service;

import com.example.demo.entity.ActivityLog;
import com.example.demo.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityLogService {
    
    private final ActivityLogRepository activityLogRepository;
    
    /**
     * Log an activity with all details
     */
    @Transactional
    public ActivityLog logActivity(Long userId, Long adminId, String actionType, String entityType, 
                                 Long entityId, String description, String oldValues, String newValues,
                                 HttpServletRequest request) {
        try {
            ActivityLog activityLog = ActivityLog.builder()
                .userId(userId)
                .adminId(adminId)
                .actionType(actionType)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .oldValues(oldValues)
                .newValues(newValues)
                .ipAddress(getClientIpAddress(request))
                .userAgent(request != null ? request.getHeader("User-Agent") : null)
                .sessionId(request != null ? request.getSession().getId() : null)
                .severity(ActivityLog.Severity.INFO)
                .category(determineCategory(actionType))
                .build();
            
            ActivityLog saved = activityLogRepository.save(activityLog);
            log.debug("Activity logged: {} - {}", actionType, description);
            return saved;
            
        } catch (Exception e) {
            log.error("Failed to log activity: {}", e.getMessage());
            return null; // Don't throw exception to avoid breaking main functionality
        }
    }
    
    /**
     * Log a simple activity
     */
    @Transactional
    public ActivityLog logActivity(Long userId, Long adminId, String actionType, String description, HttpServletRequest request) {
        return logActivity(userId, adminId, actionType, null, null, description, null, null, request);
    }
    
    /**
     * Log an admin action
     */
    @Transactional
    public ActivityLog logAdminAction(Long adminId, String actionType, String entityType, Long entityId, 
                                    String description, String oldValues, String newValues, HttpServletRequest request) {
        return logActivity(null, adminId, actionType, entityType, entityId, description, oldValues, newValues, request);
    }
    
    /**
     * Log a user action
     */
    @Transactional
    public ActivityLog logUserAction(Long userId, String actionType, String entityType, Long entityId, 
                                   String description, HttpServletRequest request) {
        return logActivity(userId, null, actionType, entityType, entityId, description, null, null, request);
    }
    
    /**
     * Log a system action
     */
    @Transactional
    public ActivityLog logSystemAction(String actionType, String description, String severity) {
        try {
            ActivityLog activityLog = ActivityLog.builder()
                .actionType(actionType)
                .description(description)
                .severity(severity)
                .category(ActivityLog.Category.SYSTEM)
                .build();
            
            return activityLogRepository.save(activityLog);
        } catch (Exception e) {
            log.error("Failed to log system activity: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Get activity logs with filters
     */
    public Page<ActivityLog> getActivityLogs(Long userId, Long adminId, String actionType, String category, 
                                           String severity, LocalDateTime startDate, LocalDateTime endDate, 
                                           String searchTerm, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return activityLogRepository.findWithFilters(userId, adminId, actionType, category, severity, 
                                                   startDate, endDate, searchTerm, pageable);
    }
    
    /**
     * Get recent activity for dashboard
     */
    public Page<ActivityLog> getRecentActivity(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return activityLogRepository.findRecentActivity(pageable);
    }
    
    /**
     * Get activity statistics
     */
    public Map<String, Object> getActivityStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        Object[] stats = activityLogRepository.getActivityStatistics(startDate, endDate);
        Map<String, Object> result = new HashMap<>();
        
        if (stats != null && stats.length >= 5) {
            result.put("totalLogs", stats[0]);
            result.put("uniqueUsers", stats[1]);
            result.put("uniqueAdmins", stats[2]);
            result.put("errorCount", stats[3]);
            result.put("warningCount", stats[4]);
        } else {
            result.put("totalLogs", 0);
            result.put("uniqueUsers", 0);
            result.put("uniqueAdmins", 0);
            result.put("errorCount", 0);
            result.put("warningCount", 0);
        }
        
        return result;
    }
    
    /**
     * Get activity counts by action type
     */
    public Map<String, Long> getActivityCountsByActionType() {
        List<Object[]> counts = activityLogRepository.countByActionType();
        Map<String, Long> result = new HashMap<>();
        
        for (Object[] count : counts) {
            result.put((String) count[0], (Long) count[1]);
        }
        
        return result;
    }
    
    /**
     * Get activity counts by category
     */
    public Map<String, Long> getActivityCountsByCategory() {
        List<Object[]> counts = activityLogRepository.countByCategory();
        Map<String, Long> result = new HashMap<>();
        
        for (Object[] count : counts) {
            result.put((String) count[0], (Long) count[1]);
        }
        
        return result;
    }
    
    /**
     * Get activity counts by severity
     */
    public Map<String, Long> getActivityCountsBySeverity() {
        List<Object[]> counts = activityLogRepository.countBySeverity();
        Map<String, Long> result = new HashMap<>();
        
        for (Object[] count : counts) {
            result.put((String) count[0], (Long) count[1]);
        }
        
        return result;
    }
    
    /**
     * Get logs by IP address (for security monitoring)
     */
    public List<ActivityLog> getLogsByIpAddress(String ipAddress) {
        return activityLogRepository.findByIpAddressOrderByCreatedAtDesc(ipAddress);
    }
    
    /**
     * Get logs by session ID
     */
    public List<ActivityLog> getLogsBySessionId(String sessionId) {
        return activityLogRepository.findBySessionIdOrderByCreatedAtDesc(sessionId);
    }
    
    /**
     * Determine category based on action type
     */
    private String determineCategory(String actionType) {
        if (actionType == null) return ActivityLog.Category.SYSTEM;
        
        switch (actionType) {
            case ActivityLog.ActionType.LOGIN:
            case ActivityLog.ActionType.LOGOUT:
                return ActivityLog.Category.AUTHENTICATION;
            case ActivityLog.ActionType.USER_CREATED:
            case ActivityLog.ActionType.USER_UPDATED:
            case ActivityLog.ActionType.USER_SUSPENDED:
            case ActivityLog.ActionType.USER_ACTIVATED:
                return ActivityLog.Category.USER_MANAGEMENT;
            case ActivityLog.ActionType.COMMISSION_APPROVED:
            case ActivityLog.ActionType.COMMISSION_REJECTED:
            case ActivityLog.ActionType.COMMISSION_CREATED:
                return ActivityLog.Category.COMMISSION;
            case ActivityLog.ActionType.ORDER_CREATED:
                return ActivityLog.Category.ORDER;
            case ActivityLog.ActionType.PAYMENT_PROCESSED:
                return ActivityLog.Category.PAYMENT;
            case ActivityLog.ActionType.SETTINGS_UPDATED:
                return ActivityLog.Category.SETTINGS;
            default:
                return ActivityLog.Category.SYSTEM;
        }
    }
    
    /**
     * Get client IP address from request
     */
    private String getClientIpAddress(HttpServletRequest request) {
        if (request == null) return null;
        
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}
