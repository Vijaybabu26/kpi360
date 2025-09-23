package com.kpi360.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kpi360.dto.CreateTrainingRequest;
import com.kpi360.dto.UpdateTrainingRequest;
import com.kpi360.model.Company;
import com.kpi360.model.Training;
import com.kpi360.repository.CompanyRepository;
import com.kpi360.repository.TrainingRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing training courses.
 * Contains the business logic for all CRUD operations.
 */
@Service
@Transactional
public class TrainingService {

    private final TrainingRepository trainingRepository;
    private final CompanyRepository companyRepository;

    public TrainingService(TrainingRepository trainingRepository, CompanyRepository companyRepository) {
        this.trainingRepository = trainingRepository;
        this.companyRepository = companyRepository;
    }

    /**
     * Creates a new training course for a company.
     *
     * @param companyId The ID of the company.
     * @param request The DTO containing the new course details.
     * @return The created Training entity.
     * @throws IllegalArgumentException if the company is not found.
     */
    public Training createTraining(Long companyId, CreateTrainingRequest request) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new IllegalArgumentException("Company with ID " + companyId + " not found"));

        Training training = new Training();
        training.setCourseName(request.getCourseName());
        training.setProvider(request.getProvider());
        training.setDescription(request.getDescription());
        training.setDurationHours(request.getDurationHours());
        training.setCompany(company);
        training.setCreatedOn(LocalDateTime.now());
        training.setUpdatedOn(LocalDateTime.now());
        return trainingRepository.save(training);
    }

    /**
     * Retrieves all training courses for a specific company.
     *
     * @param companyId The ID of the company.
     * @return A list of Training entities.
     */
    public List<Training> getAllTrainingsByCompanyId(Long companyId) {
        return trainingRepository.findByCompanyCompanyId(companyId);
    }

    /**
     * Retrieves a single training course by its ID.
     *
     * @param trainingId The ID of the training course.
     * @return An Optional containing the Training entity if found, otherwise empty.
     */
    public Optional<Training> getTrainingById(Long trainingId) {
        return trainingRepository.findById(trainingId);
    }

    /**
     * Updates an existing training course.
     *
     * @param trainingId The ID of the course to update.
     * @param request The DTO containing the updated course details.
     * @return An Optional containing the updated Training entity if found, otherwise empty.
     */
    public Optional<Training> updateTraining(Long trainingId, UpdateTrainingRequest request) {
        return trainingRepository.findById(trainingId).map(training -> {
            training.setCourseName(request.getCourseName());
            training.setProvider(request.getProvider());
            training.setDescription(request.getDescription());
            training.setDurationHours(request.getDurationHours());
            training.setUpdatedOn(LocalDateTime.now());
            return trainingRepository.save(training);
        });
    }

    /**
     * Deletes a training course by its ID.
     *
     * @param trainingId The ID of the course to delete.
     * @return true if the course was found and deleted, false otherwise.
     */
    public boolean deleteTraining(Long trainingId) {
        return trainingRepository.findById(trainingId).map(training -> {
            trainingRepository.delete(training);
            return true;
        }).orElse(false);
    }
}