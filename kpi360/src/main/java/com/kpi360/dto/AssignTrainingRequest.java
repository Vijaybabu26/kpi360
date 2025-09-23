package com.kpi360.dto;

import java.time.LocalDate;

public class AssignTrainingRequest {
    private Long empId;
    private Long courseId;
    private LocalDate dueDate;

    // getters and setters
    public Long getEmpId() { return empId; }
    public void setEmpId(Long empId) { this.empId = empId; }

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}
