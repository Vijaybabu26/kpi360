package com.kpi360.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.kpi360.dto.CreateTrainingRequest;
import com.kpi360.dto.TrainingResponse;
import com.kpi360.dto.UpdateTrainingRequest;
import com.kpi360.model.Training;
import com.kpi360.service.TrainingService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for managing training courses.
 * Exposes API endpoints for CRUD operations.
 */
@RestController
@RequestMapping("/courses")
public class TrainingController {

    private final TrainingService trainingService;

    public TrainingController(TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    /**
     * POST /courses/company/{companyId}
     * Adds a new training course for a company.
     *
     * @param companyId The ID of the company.
     * @param request The request body containing new course details.
     * @return ResponseEntity with the created course details.
     */
    @PostMapping("/company/{companyId}")
    public ResponseEntity<TrainingResponse> addCourse(@PathVariable Long companyId, @RequestBody CreateTrainingRequest request) {
        try {
            Training training = trainingService.createTraining(companyId, request);
            TrainingResponse response = convertToResponse(training);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * GET /courses/company/{companyId}
     * Gets all training courses for a specific company.
     *
     * @param companyId The ID of the company.
     * @return ResponseEntity with a list of all courses for that company.
     */
    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<TrainingResponse>> getAllCourses(@PathVariable Long companyId) {
        List<Training> trainings = trainingService.getAllTrainingsByCompanyId(companyId);
        List<TrainingResponse> responses = trainings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

    /**
     * GET /courses/{courseId}
     * Gets the details of a specific training course.
     *
     * @param courseId The ID of the course to retrieve.
     * @return ResponseEntity with the course details or NOT_FOUND if not found.
     */
    @GetMapping("/{courseId}")
    public ResponseEntity<TrainingResponse> getCourseById(@PathVariable Long courseId) {
        return trainingService.getTrainingById(courseId)
                .map(training -> {
                    TrainingResponse response = convertToResponse(training);
                    return new ResponseEntity<>(response, HttpStatus.OK);
                })
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * PUT /courses/{courseId}
     * Updates the details of an existing training course.
     *
     * @param courseId The ID of the course to update.
     * @param request The request body with the updated details.
     * @return ResponseEntity with the updated course details or NOT_FOUND.
     */
    @PutMapping("/{courseId}")
    public ResponseEntity<TrainingResponse> updateCourse(@PathVariable Long courseId, @RequestBody UpdateTrainingRequest request) {
        return trainingService.updateTraining(courseId, request)
                .map(training -> {
                    TrainingResponse response = convertToResponse(training);
                    return new ResponseEntity<>(response, HttpStatus.OK);
                })
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * DELETE /courses/{courseId}
     * Deletes a training course.
     *
     * @param courseId The ID of the course to delete.
     * @return ResponseEntity with no content or NOT_FOUND.
     */
    @DeleteMapping("/{courseId}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long courseId) {
        boolean isDeleted = trainingService.deleteTraining(courseId);
        if (isDeleted) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Helper method to convert the Training entity to a TrainingResponse DTO.
     *
     * @param training The Training entity to convert.
     * @return The populated TrainingResponse DTO.
     */
    private TrainingResponse convertToResponse(Training training) {
        TrainingResponse response = new TrainingResponse();
        response.setTrainingId(training.getTrainingId());
        response.setCourseName(training.getCourseName());
        response.setProvider(training.getProvider());
        response.setDescription(training.getDescription());
        response.setDurationHours(training.getDurationHours());
        response.setCreatedOn(training.getCreatedOn());
        response.setUpdatedOn(training.getUpdatedOn());
        return response;
    }
}