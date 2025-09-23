package com.kpi360.controller;

import com.kpi360.dto.*;
import com.kpi360.model.EmployeeTraining;
import com.kpi360.service.EmployeeTrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/trainings")
public class EmployeeTrainingController {

    @Autowired
    private EmployeeTrainingService employeeTrainingService;

    // Admin APIs
    @PostMapping("/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignTraining(
            @RequestParam Long changedByEmpId,
            @Valid @RequestBody AssignTrainingRequest request) {
        try {
            EmployeeTraining employeeTraining = employeeTrainingService.assignTraining(changedByEmpId, request);
            return new ResponseEntity<>(employeeTraining, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Bad Request", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal Server Error", "An unexpected error occurred"));
        }
    }

    @PostMapping("/assign-bulk")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignBulkTraining(
            @RequestParam Long changedByEmpId,
            @Valid @RequestBody AssignBulkRequest request) {
        try {
            List<EmployeeTraining> employeeTrainings = employeeTrainingService.assignBulkTraining(
                    changedByEmpId, request.getEmployeeIds(), request.getCourseId(), request.getDueDate());
            return new ResponseEntity<>(employeeTrainings, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Bad Request", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal Server Error", "An unexpected error occurred"));
        }
    }

    @PutMapping("/{trainingId}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> verifyTraining(
            @PathVariable Long trainingId,
            @Valid @RequestBody VerifyRequest request) {
        try {
            Optional<EmployeeTraining> employeeTraining = employeeTrainingService.verifyTraining(trainingId, request.isVerified());
            if (employeeTraining.isPresent()) {
                return new ResponseEntity<>(employeeTraining.get(), HttpStatus.OK);
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Not Found", "Training assignment with ID " + trainingId + " not found"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Bad Request", e.getMessage()));
        }
    }

    @GetMapping("/company/{companyId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getTrainingsByCompanyId(@PathVariable Long companyId) {
        try {
            List<EmployeeTraining> trainings = employeeTrainingService.getTrainingsByCompanyId(companyId);
            return new ResponseEntity<>(trainings, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Bad Request", e.getMessage()));
        }
    }

    @GetMapping("/course/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getTrainingsByCourseId(@PathVariable Long courseId) {
        try {
            List<EmployeeTraining> trainings = employeeTrainingService.getTrainingsByCourseId(courseId);
            return new ResponseEntity<>(trainings, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Bad Request", e.getMessage()));
        }
    }

    // Employee APIs
    @GetMapping("/employee/{empId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<?> getTrainingsByEmployeeId(@PathVariable Long empId) {
        try {
            List<EmployeeTraining> trainings = employeeTrainingService.getTrainingsByEmployeeId(empId);
            if (trainings.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ErrorResponse("Not Found", "No trainings found for employee with ID " + empId));
            }
            return new ResponseEntity<>(trainings, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Bad Request", e.getMessage()));
        }
    }

    @PutMapping("/{trainingId}/update-progress")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<?> updateProgress(
            @PathVariable Long trainingId,
            @Valid @RequestBody UpdateProgressRequest request) {
        try {
            Optional<EmployeeTraining> employeeTraining = employeeTrainingService.updateProgress(trainingId, request.getStatus(), request.getCompletionDate());
            if (employeeTraining.isPresent()) {
                return new ResponseEntity<>(employeeTraining.get(), HttpStatus.OK);
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Not Found", "Training assignment with ID " + trainingId + " not found"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Bad Request", e.getMessage()));
        }
    }

    @PutMapping("/{trainingId}/feedback")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<?> submitFeedback(
            @PathVariable Long trainingId,
            @Valid @RequestBody FeedbackRequest request) {
        try {
            Optional<EmployeeTraining> employeeTraining = employeeTrainingService.submitFeedback(trainingId, request.getFeedback(), request.getScore());
            if (employeeTraining.isPresent()) {
                return new ResponseEntity<>(employeeTraining.get(), HttpStatus.OK);
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Not Found", "Training assignment with ID " + trainingId + " not found"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Bad Request", e.getMessage()));
        }
    }

    @PostMapping("/{trainingId}/upload-certificate")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<?> uploadCertificate(
            @PathVariable Long trainingId,
            @RequestParam("file") MultipartFile file) {
        if (file.isEmpty() || !isValidFileType(file)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Bad Request", "Invalid or empty file. Only PDF or JPG allowed."));
        }
        try {
            Optional<EmployeeTraining> employeeTraining = employeeTrainingService.uploadCertificate(trainingId, file);
            if (employeeTraining.isPresent()) {
                return new ResponseEntity<>(employeeTraining.get(), HttpStatus.OK);
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Not Found", "Training assignment with ID " + trainingId + " not found"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Bad Request", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal Server Error", e.getMessage()));
        }
    }

    @GetMapping("/{trainingId}/certificate")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<?> downloadCertificate(@PathVariable Long trainingId) {
        try {
            Optional<byte[]> certificate = employeeTrainingService.downloadCertificate(trainingId);
            if (certificate.isPresent()) {
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=certificate_" + trainingId + ".pdf")
                        .body(certificate.get());
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Not Found", "Certificate for training ID " + trainingId + " not found"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal Server Error", e.getMessage()));
        }
    }

    @GetMapping("/employee/{empId}/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<?> getEmployeeTrainingSummary(@PathVariable Long empId) {
        try {
            TrainingSummary summary = employeeTrainingService.getEmployeeTrainingSummary(empId);
            return new ResponseEntity<>(summary, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Bad Request", e.getMessage()));
        }
    }

    @GetMapping("/company/{companyId}/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getCompanyTrainingSummary(@PathVariable Long companyId) {
        try {
            TrainingSummary summary = employeeTrainingService.getCompanyTrainingSummary(companyId);
            return new ResponseEntity<>(summary, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("Bad Request", e.getMessage()));
        }
    }

    private boolean isValidFileType(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType != null && (
                contentType.equals("application/pdf") ||
                contentType.equals("image/jpeg") ||
                contentType.equals("image/jpg"));
    }

    // Inner classes for request payloads
    public static class AssignTrainingRequest {
        private Long empId;
        private Long courseId;
        private LocalDate dueDate;

        public Long getEmpId() { return empId; }
        public void setEmpId(Long empId) { this.empId = empId; }
        public Long getCourseId() { return courseId; }
        public void setCourseId(Long courseId) { this.courseId = courseId; }
        public LocalDate getDueDate() { return dueDate; }
        public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    }

    public static class AssignBulkRequest {
        private Long[] employeeIds;
        private Long courseId;
        private LocalDate dueDate;

        public Long[] getEmployeeIds() { return employeeIds; }
        public void setEmployeeIds(Long[] employeeIds) { this.employeeIds = employeeIds; }
        public Long getCourseId() { return courseId; }
        public void setCourseId(Long courseId) { this.courseId = courseId; }
        public LocalDate getDueDate() { return dueDate; }
        public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    }

    public static class VerifyRequest {
        private boolean isVerified;

        public boolean isVerified() { return isVerified; }
        public void setVerified(boolean isVerified) { this.isVerified = isVerified; }
    }

    public static class UpdateProgressRequest {
        private String status;
        private LocalDate completionDate;

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public LocalDate getCompletionDate() { return completionDate; }
        public void setCompletionDate(LocalDate completionDate) { this.completionDate = completionDate; }
    }

    public static class FeedbackRequest {
        private String feedback;
        private Double score;

        public String getFeedback() { return feedback; }
        public void setFeedback(String feedback) { this.feedback = feedback; }
        public Double getScore() { return score; }
        public void setScore(Double score) { this.score = score; }
    }

    public static class ErrorResponse {
        private String error;
        private String message;

        public ErrorResponse(String error, String message) {
            this.error = error;
            this.message = message;
        }

        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}