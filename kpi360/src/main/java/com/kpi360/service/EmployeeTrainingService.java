package com.kpi360.service;

import com.kpi360.dto.*;
import com.kpi360.model.Employee;
import com.kpi360.model.EmployeeTraining;
import com.kpi360.model.Training;
import com.kpi360.repository.EmployeeRepository;
import com.kpi360.repository.EmployeeTrainingRepository;
import com.kpi360.repository.TrainingRepository;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmployeeTrainingService {

    private final EmployeeTrainingRepository employeeTrainingRepository;
    private final EmployeeRepository employeeRepository;
    private final TrainingRepository trainingRepository;
    private final String uploadDir;

    public EmployeeTrainingService(
            EmployeeTrainingRepository employeeTrainingRepository,
            EmployeeRepository employeeRepository,
            TrainingRepository trainingRepository,
            @Value("${upload.dir.training.certificates}") String uploadDir) {
        this.employeeTrainingRepository = employeeTrainingRepository;
        this.employeeRepository = employeeRepository;
        this.trainingRepository = trainingRepository;
        this.uploadDir = uploadDir;
    }

    public EmployeeTraining assignTraining(Long changedByEmpId, com.kpi360.controller.EmployeeTrainingController.@Valid AssignTrainingRequest request) {
        if (request == null || request.getEmpId() == null || request.getCourseId() == null) {
            throw new IllegalArgumentException("Employee ID and Training ID must be provided");
        }

        Employee employee = employeeRepository.findById(request.getEmpId())
                .orElseThrow(() -> new IllegalArgumentException("Employee with ID " + request.getEmpId() + " not found"));

        Training training = trainingRepository.findById(request.getCourseId())
                .orElseThrow(() -> new IllegalArgumentException("Training with ID " + request.getCourseId() + " not found"));

        

        // Check if the employee who is assigning the training exists
        employeeRepository.findById(changedByEmpId)
                .orElseThrow(() -> new IllegalArgumentException("Admin employee with ID " + changedByEmpId + " not found"));

        EmployeeTraining employeeTraining = new EmployeeTraining();
        employeeTraining.setEmployee(employee);
        employeeTraining.setTraining(training);
        employeeTraining.setAssignedDate(LocalDate.now());
        employeeTraining.setDueDate(request.getDueDate());
        employeeTraining.setStatus(EmployeeTraining.Status.ASSIGNED);
        employeeTraining.setVerified(false);

        return employeeTrainingRepository.save(employeeTraining);
    }

    public List<EmployeeTraining> assignBulkTraining(Long changedByEmpId, Long[] employeeIds, Long courseId, LocalDate dueDate) {
        Training training = trainingRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Training with ID " + courseId + " not found"));

        if (!training.isActive()) {
            throw new IllegalArgumentException("Cannot assign inactive training");
        }

        // Check if the employee who is assigning the training exists
        employeeRepository.findById(changedByEmpId)
                .orElseThrow(() -> new IllegalArgumentException("Admin employee with ID " + changedByEmpId + " not found"));

        return Arrays.stream(employeeIds)
                .map(empId -> {
                    Employee employee = employeeRepository.findById(empId)
                            .orElseThrow(() -> new IllegalArgumentException("Employee with ID " + empId + " not found"));
                    EmployeeTraining employeeTraining = new EmployeeTraining();
                    employeeTraining.setEmployee(employee);
                    employeeTraining.setTraining(training);
                    employeeTraining.setAssignedDate(LocalDate.now());
                    employeeTraining.setDueDate(dueDate);
                    employeeTraining.setStatus(EmployeeTraining.Status.ASSIGNED);
                    employeeTraining.setVerified(false);
                    return employeeTrainingRepository.save(employeeTraining);
                })
                .collect(Collectors.toList());
    }

    public Optional<EmployeeTraining> verifyTraining(Long trainingId, boolean isVerified) {
        return employeeTrainingRepository.findById(trainingId).map(employeeTraining -> {
            if (employeeTraining.getStatus() != EmployeeTraining.Status.COMPLETED) {
                throw new IllegalArgumentException("Training must be completed to verify");
            }
            if (employeeTraining.getCertificateFile() == null) {
                throw new IllegalArgumentException("Certificate is required for verification");
            }
            employeeTraining.setVerified(isVerified);
            return employeeTrainingRepository.save(employeeTraining);
        });
    }

    public List<EmployeeTraining> getTrainingsByCompanyId(Long companyId) {
        return employeeTrainingRepository.findByTrainingCompanyCompanyId(companyId);
    }

    public List<EmployeeTraining> getTrainingsByCourseId(Long courseId) {
        return employeeTrainingRepository.findByTrainingTrainingId(courseId);
    }

    public List<EmployeeTraining> getTrainingsByEmployeeId(Long empId) {
        employeeRepository.findById(empId)
                .orElseThrow(() -> new IllegalArgumentException("Employee with ID " + empId + " not found"));
        return employeeTrainingRepository.findByEmployeeEmpId(empId);
    }

    public Optional<EmployeeTraining> updateProgress(Long trainingId, String status, LocalDate completionDate) {
        return employeeTrainingRepository.findById(trainingId).map(employeeTraining -> {
            try {
                EmployeeTraining.Status enumStatus = EmployeeTraining.Status.valueOf(status.toUpperCase());
                if (enumStatus == EmployeeTraining.Status.COMPLETED && employeeTraining.getCertificateFile() == null) {
                    throw new IllegalArgumentException("Certificate is required to mark training as completed");
                }
                employeeTraining.setStatus(enumStatus);
                if (enumStatus == EmployeeTraining.Status.COMPLETED) {
                    employeeTraining.setCompletionDate(completionDate != null ? completionDate : LocalDate.now());
                }
                return employeeTrainingRepository.save(employeeTraining);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid status: " + status);
            }
        });
    }

    public Optional<EmployeeTraining> submitFeedback(Long trainingId, String feedback, Double score) {
        if (score != null && (score < 0 || score > 5)) {
            throw new IllegalArgumentException("Score must be between 0 and 5");
        }
        return employeeTrainingRepository.findById(trainingId).map(employeeTraining -> {
            if (employeeTraining.getStatus() != EmployeeTraining.Status.COMPLETED) {
                throw new IllegalArgumentException("Feedback can only be submitted for completed trainings");
            }
            employeeTraining.setFeedback(feedback);
            employeeTraining.setScore(score);
            return employeeTrainingRepository.save(employeeTraining);
        });
    }

    public Optional<EmployeeTraining> uploadCertificate(Long trainingId, MultipartFile file) {
        try {
            String contentType = file.getContentType();
            if (!contentType.equals("application/pdf") && !contentType.equals("image/jpeg") && !contentType.equals("image/jpg")) {
                throw new IllegalArgumentException("Only PDF or JPG files are allowed");
            }
            return employeeTrainingRepository.findById(trainingId).map(employeeTraining -> {
                try {
                    String fileName = trainingId + "_" + file.getOriginalFilename();
                    Path filePath = Paths.get(uploadDir, fileName);
                    Files.createDirectories(filePath.getParent());
                    Files.write(filePath, file.getBytes());
                    employeeTraining.setCertificateFile(filePath.toString());
                    return employeeTrainingRepository.save(employeeTraining);
                } catch (IOException e) {
                    throw new RuntimeException("Failed to upload certificate: " + e.getMessage());
                }
            });
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        }
    }

    public Optional<byte[]> downloadCertificate(Long trainingId) {
        return employeeTrainingRepository.findById(trainingId)
                .filter(employeeTraining -> employeeTraining.getCertificateFile() != null)
                .map(employeeTraining -> {
                    try {
                        return Files.readAllBytes(Paths.get(employeeTraining.getCertificateFile()));
                    } catch (IOException e) {
                        throw new RuntimeException("Failed to download certificate: " + e.getMessage());
                    }
                });
    }

    public TrainingSummary getEmployeeTrainingSummary(Long empId) {
        employeeRepository.findById(empId)
                .orElseThrow(() -> new IllegalArgumentException("Employee with ID " + empId + " not found"));
        List<EmployeeTraining> trainings = employeeTrainingRepository.findByEmployeeEmpId(empId);
        TrainingSummary summary = new TrainingSummary();
        summary.setAssignedCount(trainings.stream().filter(t -> t.getStatus() == EmployeeTraining.Status.ASSIGNED).count());
        summary.setInProgressCount(trainings.stream().filter(t -> t.getStatus() == EmployeeTraining.Status.IN_PROGRESS).count());
        summary.setCompletedCount(trainings.stream().filter(t -> t.getStatus() == EmployeeTraining.Status.COMPLETED).count());
        return summary;
    }

    public TrainingSummary getCompanyTrainingSummary(Long companyId) {
        List<EmployeeTraining> trainings = employeeTrainingRepository.findByTrainingCompanyCompanyId(companyId);
        TrainingSummary summary = new TrainingSummary();
        summary.setAssignedCount(trainings.stream().filter(t -> t.getStatus() == EmployeeTraining.Status.ASSIGNED).count());
        summary.setInProgressCount(trainings.stream().filter(t -> t.getStatus() == EmployeeTraining.Status.IN_PROGRESS).count());
        summary.setCompletedCount(trainings.stream().filter(t -> t.getStatus() == EmployeeTraining.Status.COMPLETED).count());
        return summary;
    }
}