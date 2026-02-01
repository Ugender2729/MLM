package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "activity_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ActivityLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id")
    private Long userId; // User who performed the action (null for system actions)
    
    @Column(name = "admin_id")
    private Long adminId; // Admin who performed the action (null for user actions)
    
    @Column(name = "action_type", nullable = false, length = 50)
    private String actionType; // LOGIN, LOGOUT, USER_CREATED, USER_UPDATED, COMMISSION_APPROVED, etc.
    
    @Column(name = "entity_type", length = 50)
    private String entityType; // USER, COMMISSION, ORDER, PAYMENT, SETTINGS, etc.
    
    @Column(name = "entity_id")
    private Long entityId; // ID of the affected entity
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description; // Human-readable description of the action
    
    @Column(name = "old_values", columnDefinition = "TEXT")
    private String oldValues; // JSON string of old values (for updates)
    
    @Column(name = "new_values", columnDefinition = "TEXT")
    private String newValues; // JSON string of new values (for updates)
    
    @Column(name = "ip_address", length = 45)
    private String ipAddress; // IP address of the user
    
    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent; // Browser/client information
    
    @Column(name = "session_id", length = 100)
    private String sessionId; // Session identifier
    
    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "severity", length = 20)
    @Builder.Default
    private String severity = "INFO"; // INFO, WARNING, ERROR, CRITICAL
    
    @Column(name = "category", length = 30)
    private String category; // AUTHENTICATION, USER_MANAGEMENT, COMMISSION, SYSTEM, etc.
    
    // Helper methods
    public boolean isAdminAction() {
        return adminId != null;
    }
    
    public boolean isUserAction() {
        return userId != null && adminId == null;
    }
    
    public boolean isSystemAction() {
        return userId == null && adminId == null;
    }
    
    // Common action types
    public static class ActionType {
        public static final String LOGIN = "LOGIN";
        public static final String LOGOUT = "LOGOUT";
        public static final String USER_CREATED = "USER_CREATED";
        public static final String USER_UPDATED = "USER_UPDATED";
        public static final String USER_SUSPENDED = "USER_SUSPENDED";
        public static final String USER_ACTIVATED = "USER_ACTIVATED";
        public static final String COMMISSION_APPROVED = "COMMISSION_APPROVED";
        public static final String COMMISSION_REJECTED = "COMMISSION_REJECTED";
        public static final String COMMISSION_CREATED = "COMMISSION_CREATED";
        public static final String ORDER_CREATED = "ORDER_CREATED";
        public static final String PAYMENT_PROCESSED = "PAYMENT_PROCESSED";
        public static final String SETTINGS_UPDATED = "SETTINGS_UPDATED";
        public static final String BULK_OPERATION = "BULK_OPERATION";
        public static final String SYSTEM_ERROR = "SYSTEM_ERROR";
    }
    
    // Common categories
    public static class Category {
        public static final String AUTHENTICATION = "AUTHENTICATION";
        public static final String USER_MANAGEMENT = "USER_MANAGEMENT";
        public static final String COMMISSION = "COMMISSION";
        public static final String ORDER = "ORDER";
        public static final String PAYMENT = "PAYMENT";
        public static final String SYSTEM = "SYSTEM";
        public static final String SETTINGS = "SETTINGS";
    }
    
    // Severity levels
    public static class Severity {
        public static final String INFO = "INFO";
        public static final String WARNING = "WARNING";
        public static final String ERROR = "ERROR";
        public static final String CRITICAL = "CRITICAL";
    }
}
