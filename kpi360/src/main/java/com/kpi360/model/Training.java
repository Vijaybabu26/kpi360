package com.kpi360.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "kpi_360_training")
public class Training {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_training_id")
    private Long trainingId;

    @Column(name = "kpi_360_course_name", nullable = false, length = 200)
    private String courseName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "kpi_360_provider", length = 200)
    private String provider;

    @Column(name = "kpi_360_description", length = 500)
    private String description;

    @Column(name = "kpi_360_duration_hours")
    private Integer durationHours;

    @Column(name = "kpi_360_active", nullable = false)
    private boolean active = true;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime createdOn = LocalDateTime.now();

    @Column(name = "kpi_360_updated_on")
    private LocalDateTime updatedOn = LocalDateTime.now();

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

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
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
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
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

    @Override
    public String toString() {
        return "CourseMaster [trainingId=" + trainingId + ", courseName=" + courseName + ", company=" + company
                + ", provider=" + provider + ", description=" + description + ", durationHours=" + durationHours
                + ", active=" + active + ", createdOn=" + createdOn + ", updatedOn=" + updatedOn + "]";
    }

    public Training() {
    }

    public Training(Long trainingId, String courseName, Company company, String provider, String description,
                       Integer durationHours, boolean active, LocalDateTime createdOn, LocalDateTime updatedOn) {
        this.trainingId = trainingId;
        this.courseName = courseName;
        this.company = company;
        this.provider = provider;
        this.description = description;
        this.durationHours = durationHours;
        this.active = active;
        this.createdOn = createdOn;
        this.updatedOn = updatedOn;
    }
}
//package com.kpi360.model;
//import jakarta.persistence.*;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.Arrays;
//
//
//@Entity
//@Table(name = "kpi_360_training")
//public class Training {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    @Column(name = "kpi_360_training_id")
//    private Long trainingId;
//
//    @Column(name = "kpi_360_course_name", nullable = false, length = 200)
//    private String courseName;
//    
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "company_id", nullable = false)
//    private Company company;
//
//    @Column(name = "kpi_360_provider", length = 200)
//    private String provider;
//
//    @Column(name = "kpi_360_description", length = 500)
//    private String description;
//
//    @Column(name = "kpi_360_duration_hours")
//    private Integer durationHours;
//
//    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
//    private LocalDateTime createdOn = LocalDateTime.now();
//
//    @Column(name = "kpi_360_updated_on")
//    private LocalDateTime updatedOn = LocalDateTime.now();
//
//	public Long getTrainingId() {
//		return trainingId;
//	}
//
//	public void setTrainingId(Long trainingId) {
//		this.trainingId = trainingId;
//	}
//
//	public String getCourseName() {
//		return courseName;
//	}
//
//	public void setCourseName(String courseName) {
//		this.courseName = courseName;
//	}
//
//	public String getProvider() {
//		return provider;
//	}
//
//	public void setProvider(String provider) {
//		this.provider = provider;
//	}
//
//	public String getDescription() {
//		return description;
//	}
//
//	public void setDescription(String description) {
//		this.description = description;
//	}
//
//	public Integer getDurationHours() {
//		return durationHours;
//	}
//
//	public void setDurationHours(Integer durationHours) {
//		this.durationHours = durationHours;
//	}
//
//	public LocalDateTime getCreatedOn() {
//		return createdOn;
//	}
//
//	public void setCreatedOn(LocalDateTime createdOn) {
//		this.createdOn = createdOn;
//	}
//
//	public LocalDateTime getUpdatedOn() {
//		return updatedOn;
//	}
//
//	public void setUpdatedOn(LocalDateTime updatedOn) {
//		this.updatedOn = updatedOn;
//	}
//
//	public Company getCompany() {
//		return company;
//	}
//
//	public void setCompany(Company company) {
//		this.company = company;
//	}
//
//	@Override
//	public String toString() {
//		return "Training [trainingId=" + trainingId + ", courseName=" + courseName + ", company=" + company
//				+ ", provider=" + provider + ", description=" + description + ", durationHours=" + durationHours
//				+ ", createdOn=" + createdOn + ", updatedOn=" + updatedOn + "]";
//	}
//
//	public Training(Long trainingId, String courseName, Company company, String provider, String description,
//			Integer durationHours, LocalDateTime createdOn, LocalDateTime updatedOn) {
//		super();
//		this.trainingId = trainingId;
//		this.courseName = courseName;
//		this.company = company;
//		this.provider = provider;
//		this.description = description;
//		this.durationHours = durationHours;
//		this.createdOn = createdOn;
//		this.updatedOn = updatedOn;
//	}
//
//	public Training() {
//		super();
//		// TODO Auto-generated constructor stub
//	}
//
//	
//}
