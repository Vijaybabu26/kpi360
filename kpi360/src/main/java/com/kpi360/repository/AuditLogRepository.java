package com.kpi360.repository;

import com.kpi360.model.AuditLog;
import com.kpi360.model.Employee;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByLogchangedBy(Employee employee);

    List<AuditLog> findByLogaffectedTable(String tableName);

    List<AuditLog> findByLogactionType(String actionType);

    List<AuditLog> findByLogrecordId(Long recordId);

    List<AuditLog> findByLogchangedByAndLogchangeDateBetween(Employee employee, LocalDateTime start, LocalDateTime end);

    List<AuditLog> findByLogaffectedTableAndLogactionType(String tableName, String actionType);

    List<AuditLog> findByLogchangeDateAfter(LocalDateTime dateTime);

    List<AuditLog> findByLogchangeDateBefore(LocalDateTime dateTime);

    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.logactionType = :actionType AND a.logchangeDate BETWEEN :start AND :end")
    Long countActionsByTypeBetweenDates(@Param("actionType") String actionType,
                                        @Param("start") LocalDateTime start,
                                        @Param("end") LocalDateTime end);

    List<AuditLog> findByLogchangedByAndLogaffectedTable(Employee employee, String tableName);

	List<AuditLog> findAll(Specification<AuditLog> spec);
}
