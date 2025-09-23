package com.kpi360.repository;

import com.kpi360.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    /**
     * Finds all notifications for a specific employee.
     *
     * @param empId The ID of the employee.
     * @return A list of notifications for the employee.
     */
	@Query("SELECT n FROM Notification n WHERE n.kpi_360_employee.empId = :empId")
	List<Notification> findByEmployeeId(@Param("empId") Long empId);

}
