package com.kpi360.dto;

import com.kpi360.model.EmployeeTraining.Status;

import java.time.LocalDate;

public class EmployeeTrainingDTO {
    private Long id;
    private Long employeeId;
    private String employeeName;
    private Long trainingId;
    private String trainingName;
    private LocalDate assignedDate;
    private LocalDate dueDate;
    private LocalDate completionDate;
    private String certificateFile;
    private String feedback;
    private Double score;
    private boolean isVerified;
    private Status status;

    // Constructor
    public EmployeeTrainingDTO(Long id, Long employeeId, String employeeName, Long trainingId, String trainingName,
                              LocalDate assignedDate, LocalDate dueDate, LocalDate completionDate,
                              String certificateFile, String feedback, Double score, boolean isVerified, Status status) {
        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.trainingId = trainingId;
        this.trainingName = trainingName;
        this.assignedDate = assignedDate;
        this.dueDate = dueDate;
        this.completionDate = completionDate;
        this.certificateFile = certificateFile;
        this.feedback = feedback;
        this.score = score;
        this.isVerified = isVerified;
        this.status = status;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public Long getTrainingId() {
        return trainingId;
    }

    public void setTrainingId(Long trainingId) {
        this.trainingId = trainingId;
    }

    public String getTrainingName() {
        return trainingName;
    }

    public void setTrainingName(String trainingName) {
        this.trainingName = trainingName;
    }

    public LocalDate getAssignedDate() {
        return assignedDate;
    }

    public void setAssignedDate(LocalDate assignedDate) {
        this.assignedDate = assignedDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getCompletionDate() {
        return completionDate;
    }

    public void setCompletionDate(LocalDate completionDate) {
        this.completionDate = completionDate;
    }

    public String getCertificateFile() {
        return certificateFile;
    }

    public void setCertificateFile(String certificateFile) {
        this.certificateFile = certificateFile;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean isVerified) {
        this.isVerified = isVerified;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}