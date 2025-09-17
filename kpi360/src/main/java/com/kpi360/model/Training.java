package com.kpi360.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

@Entity
@Table(name = "training")
public class Training {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_training_id")
    private Long trainingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_emp_id", nullable = false)
    private Employee trainingemployee;

    @Column(name = "kpi_360_course_name", nullable = false, length = 200)
    private String trainingcourseName;

    @Column(name = "kpi_360_provider", length = 200)
    private String trainingprovider;

    @Column(name = "kpi_360_completion_date")
    private LocalDate trainingcompletionDate;

    @Column(name = "kpi_360_certificate_file")
    private String trainingcertificateFile;

    @Column(name = "kpi_360_feedback", length = 500)
    private String trainingfeedback;

    @Column(name = "kpi_360_score")
    private Double trainingscore;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime trainingcreatedOn = LocalDateTime.now();

	public Long getTrainingId() {
		return trainingId;
	}

	public void setTrainingId(Long trainingId) {
		this.trainingId = trainingId;
	}

	public Employee getTrainingemployee() {
		return trainingemployee;
	}

	public void setTrainingemployee(Employee trainingemployee) {
		this.trainingemployee = trainingemployee;
	}

	public String getTrainingcourseName() {
		return trainingcourseName;
	}

	public void setTrainingcourseName(String trainingcourseName) {
		this.trainingcourseName = trainingcourseName;
	}

	public String getTrainingprovider() {
		return trainingprovider;
	}

	public void setTrainingprovider(String trainingprovider) {
		this.trainingprovider = trainingprovider;
	}

	public LocalDate getTrainingcompletionDate() {
		return trainingcompletionDate;
	}

	public void setTrainingcompletionDate(LocalDate trainingcompletionDate) {
		this.trainingcompletionDate = trainingcompletionDate;
	}

	public String getTrainingcertificateFile() {
		return trainingcertificateFile;
	}

	public void setTrainingcertificateFile(String trainingcertificateFile) {
		this.trainingcertificateFile = trainingcertificateFile;
	}

	public String getTrainingfeedback() {
		return trainingfeedback;
	}

	public void setTrainingfeedback(String trainingfeedback) {
		this.trainingfeedback = trainingfeedback;
	}

	public Double getTrainingscore() {
		return trainingscore;
	}

	public void setTrainingscore(Double trainingscore) {
		this.trainingscore = trainingscore;
	}

	public LocalDateTime getTrainingcreatedOn() {
		return trainingcreatedOn;
	}

	public void setTrainingcreatedOn(LocalDateTime trainingcreatedOn) {
		this.trainingcreatedOn = trainingcreatedOn;
	}

	public Training(Long trainingId, Employee trainingemployee, String trainingcourseName, String trainingprovider,
			LocalDate trainingcompletionDate, String trainingcertificateFile, String trainingfeedback,
			Double trainingscore, LocalDateTime trainingcreatedOn) {
		super();
		this.trainingId = trainingId;
		this.trainingemployee = trainingemployee;
		this.trainingcourseName = trainingcourseName;
		this.trainingprovider = trainingprovider;
		this.trainingcompletionDate = trainingcompletionDate;
		this.trainingcertificateFile = trainingcertificateFile;
		this.trainingfeedback = trainingfeedback;
		this.trainingscore = trainingscore;
		this.trainingcreatedOn = trainingcreatedOn;
	} 
	
	public Training() {
		super();
		// TODO Auto-generated constructor stub
	}
}