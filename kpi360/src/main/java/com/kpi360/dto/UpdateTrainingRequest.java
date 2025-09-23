package com.kpi360.dto;

//--- DTO for updating an existing training course ---
public class UpdateTrainingRequest {
private String courseName;
private String provider;
private String description;
private Integer durationHours;
private boolean isActive;

// Getters and Setters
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

public boolean isActive() {
   return isActive;
}

public void setActive(boolean active) {
   isActive = active;
}
}