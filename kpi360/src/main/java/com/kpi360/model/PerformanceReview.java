package com.kpi360.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "performance_review")
public class PerformanceReview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_review_id")
    private Long kpi_360_reviewId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_emp_id", nullable = false)
    private Employee kpi_360_employee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_reviewer_id")
    private Employee kpi_360_reviewer;

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_360_review_type")
    private ReviewType kpi_360_reviewType = ReviewType.MANAGER;

    @Column(name = "kpi_360_review_date")
    private LocalDateTime kpi_360_reviewDate = LocalDateTime.now();

    @Column(name = "kpi_360_comments", columnDefinition = "TEXT")
    private String kpi_360_comments;

    @Column(name = "kpi_360_score")
    private Double kpi_360_score;

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_360_status")
    private Status kpi_360_status = Status.DRAFT;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime kpi_360_createdOn = LocalDateTime.now();

    @Column(name = "kpi_360_updated_on")
    private LocalDateTime kpi_360_updatedOn = LocalDateTime.now();

    public enum ReviewType {
        SELF, MANAGER, PEER, _360
    }

    public enum Status {
        DRAFT, SUBMITTED, APPROVED, REJECTED
    }

	public Long getKpi_360_reviewId() {
		return kpi_360_reviewId;
	}

	public void setKpi_360_reviewId(Long kpi_360_reviewId) {
		this.kpi_360_reviewId = kpi_360_reviewId;
	}

	public Employee getKpi_360_employee() {
		return kpi_360_employee;
	}

	public void setKpi_360_employee(Employee kpi_360_employee) {
		this.kpi_360_employee = kpi_360_employee;
	}

	public Employee getKpi_360_reviewer() {
		return kpi_360_reviewer;
	}

	public void setKpi_360_reviewer(Employee kpi_360_reviewer) {
		this.kpi_360_reviewer = kpi_360_reviewer;
	}

	public ReviewType getKpi_360_reviewType() {
		return kpi_360_reviewType;
	}

	public void setKpi_360_reviewType(ReviewType kpi_360_reviewType) {
		this.kpi_360_reviewType = kpi_360_reviewType;
	}

	public LocalDateTime getKpi_360_reviewDate() {
		return kpi_360_reviewDate;
	}

	public void setKpi_360_reviewDate(LocalDateTime kpi_360_reviewDate) {
		this.kpi_360_reviewDate = kpi_360_reviewDate;
	}

	public String getKpi_360_comments() {
		return kpi_360_comments;
	}

	public void setKpi_360_comments(String kpi_360_comments) {
		this.kpi_360_comments = kpi_360_comments;
	}

	public Double getKpi_360_score() {
		return kpi_360_score;
	}

	public void setKpi_360_score(Double kpi_360_score) {
		this.kpi_360_score = kpi_360_score;
	}

	public Status getKpi_360_status() {
		return kpi_360_status;
	}

	public void setKpi_360_status(Status kpi_360_status) {
		this.kpi_360_status = kpi_360_status;
	}

	public LocalDateTime getKpi_360_createdOn() {
		return kpi_360_createdOn;
	}

	public void setKpi_360_createdOn(LocalDateTime kpi_360_createdOn) {
		this.kpi_360_createdOn = kpi_360_createdOn;
	}

	public LocalDateTime getKpi_360_updatedOn() {
		return kpi_360_updatedOn;
	}

	public void setKpi_360_updatedOn(LocalDateTime kpi_360_updatedOn) {
		this.kpi_360_updatedOn = kpi_360_updatedOn;
	}

	@Override
	public String toString() {
		return "PerformanceReview [kpi_360_reviewId=" + kpi_360_reviewId + ", kpi_360_employee=" + kpi_360_employee
				+ ", kpi_360_reviewer=" + kpi_360_reviewer + ", kpi_360_reviewType=" + kpi_360_reviewType
				+ ", kpi_360_reviewDate=" + kpi_360_reviewDate + ", kpi_360_comments=" + kpi_360_comments
				+ ", kpi_360_score=" + kpi_360_score + ", kpi_360_status=" + kpi_360_status + ", kpi_360_createdOn="
				+ kpi_360_createdOn + ", kpi_360_updatedOn=" + kpi_360_updatedOn + "]";
	}

	public PerformanceReview(Long kpi_360_reviewId, Employee kpi_360_employee, Employee kpi_360_reviewer,
			ReviewType kpi_360_reviewType, LocalDateTime kpi_360_reviewDate, String kpi_360_comments,
			Double kpi_360_score, Status kpi_360_status, LocalDateTime kpi_360_createdOn,
			LocalDateTime kpi_360_updatedOn) {
		super();
		this.kpi_360_reviewId = kpi_360_reviewId;
		this.kpi_360_employee = kpi_360_employee;
		this.kpi_360_reviewer = kpi_360_reviewer;
		this.kpi_360_reviewType = kpi_360_reviewType;
		this.kpi_360_reviewDate = kpi_360_reviewDate;
		this.kpi_360_comments = kpi_360_comments;
		this.kpi_360_score = kpi_360_score;
		this.kpi_360_status = kpi_360_status;
		this.kpi_360_createdOn = kpi_360_createdOn;
		this.kpi_360_updatedOn = kpi_360_updatedOn;
	}

	public PerformanceReview() {
		super();
		// TODO Auto-generated constructor stub
	}
    
    
    
}