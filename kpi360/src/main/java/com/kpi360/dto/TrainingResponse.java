package com.kpi360.dto;

import java.time.LocalDateTime;

//--- DTO for a training course response (used for GET requests) ---
public class TrainingResponse {
	 private Long trainingId;
	 private String courseName;
	 private String provider;
	 private String description;
	 private Integer durationHours;
	 private LocalDateTime createdOn;
	 private LocalDateTime updatedOn;

	 // Getters and Setters
	 public Long getTrainingId() {
	     return trainingId;
	 }

	 public void setTrainingId(Long trainingId) {
	     this.trainingId = trainingId;
	 }

	 public String getCourseName() {
	     return courseName;
	 }

	 public void setCourseName(String courseName) {
	     this.courseName = courseName;
	 }

	 public String getProvider() {
	     return provider;
	 }

	 public void setProvider(String provider) {
	     this.provider = provider;
	 }

	 public String getDescription() {
	     return description;
	 }

	 public void setDescription(String description) {
	     this.description = description;
	 }

	 public Integer getDurationHours() {
	     return durationHours;
	 }

	 public void setDurationHours(Integer durationHours) {
	     this.durationHours = durationHours;
	 }

	 public LocalDateTime getCreatedOn() {
	     return createdOn;
	 }

	 public void setCreatedOn(LocalDateTime createdOn) {
	     this.createdOn = createdOn;
	 }

	 public LocalDateTime getUpdatedOn() {
	     return updatedOn;
	 }

	 public void setUpdatedOn(LocalDateTime updatedOn) {
	     this.updatedOn = updatedOn;
	 }
	}
