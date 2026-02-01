package com.example.demo.repository;

import com.example.demo.entity.ActivityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    
    // Find logs by user ID
    Page<ActivityLog> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    // Find logs by admin ID
    Page<ActivityLog> findByAdminIdOrderByCreatedAtDesc(Long adminId, Pageable pageable);
    
    // Find logs by action type
    Page<ActivityLog> findByActionTypeOrderByCreatedAtDesc(String actionType, Pageable pageable);
    
    // Find logs by category
    Page<ActivityLog> findByCategoryOrderByCreatedAtDesc(String category, Pageable pageable);
    
    // Find logs by severity
    Page<ActivityLog> findBySeverityOrderByCreatedAtDesc(String severity, Pageable pageable);
    
    // Find logs by date range
    Page<ActivityLog> findByCreatedAtBetweenOrderByCreatedAtDesc(
        LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    // Find logs by entity type and ID
    Page<ActivityLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
        String entityType, Long entityId, Pageable pageable);
    
    // Complex search with multiple filters
    @Query("SELECT al FROM ActivityLog al WHERE " +
           "(:userId IS NULL OR al.userId = :userId) AND " +
           "(:adminId IS NULL OR al.adminId = :adminId) AND " +
           "(:actionType IS NULL OR al.actionType = :actionType) AND " +
           "(:category IS NULL OR al.category = :category) AND " +
           "(:severity IS NULL OR al.severity = :severity) AND " +
           "(:startDate IS NULL OR al.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR al.createdAt <= :endDate) AND " +
           "(:searchTerm IS NULL OR LOWER(al.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "ORDER BY al.createdAt DESC")
    Page<ActivityLog> findWithFilters(
        @Param("userId") Long userId,
        @Param("adminId") Long adminId,
        @Param("actionType") String actionType,
        @Param("category") String category,
        @Param("severity") String severity,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        @Param("searchTerm") String searchTerm,
        Pageable pageable);
    
    // Get recent activity for dashboard
    @Query("SELECT al FROM ActivityLog al ORDER BY al.createdAt DESC")
    Page<ActivityLog> findRecentActivity(Pageable pageable);
    
    // Count logs by action type
    @Query("SELECT al.actionType, COUNT(al) FROM ActivityLog al GROUP BY al.actionType")
    List<Object[]> countByActionType();
    
    // Count logs by category
    @Query("SELECT al.category, COUNT(al) FROM ActivityLog al GROUP BY al.category")
    List<Object[]> countByCategory();
    
    // Count logs by severity
    @Query("SELECT al.severity, COUNT(al) FROM ActivityLog al GROUP BY al.severity")
    List<Object[]> countBySeverity();
    
    // Get activity statistics for a date range
    @Query("SELECT " +
           "COUNT(al) as totalLogs, " +
           "COUNT(DISTINCT al.userId) as uniqueUsers, " +
           "COUNT(DISTINCT al.adminId) as uniqueAdmins, " +
           "COUNT(CASE WHEN al.severity = 'ERROR' THEN 1 END) as errorCount, " +
           "COUNT(CASE WHEN al.severity = 'WARNING' THEN 1 END) as warningCount " +
           "FROM ActivityLog al WHERE " +
           "(:startDate IS NULL OR al.createdAt >= :startDate) AND " +
           "(:endDate IS NULL OR al.createdAt <= :endDate)")
    Object[] getActivityStatistics(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate);
    
    // Find logs by IP address (for security monitoring)
    List<ActivityLog> findByIpAddressOrderByCreatedAtDesc(String ipAddress);
    
    // Find logs by session ID
    List<ActivityLog> findBySessionIdOrderByCreatedAtDesc(String sessionId);
}
