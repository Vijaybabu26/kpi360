package com.kpi360.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_notif_id")
    private Long kpi_360_notifId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_emp_id", nullable = false)
    private Employee kpi_360_employee;

    @Column(name = "kpi_360_message", nullable = false, columnDefinition = "TEXT")
    private String kpi_360_message;

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_360_notif_type", nullable = false)
    private NotifType kpi_360_notifType;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime kpi_360_createdOn = LocalDateTime.now();

    @Column(name = "kpi_360_is_read", nullable = false)
    private boolean kpi_360_isRead = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_360_priority")
    private Priority kpi_360_priority = Priority.MEDIUM;

    @Column(name = "kpi_360_expires_on")
    private LocalDateTime kpi_360_expiresOn;

    @Column(name = "kpi_360_related_entity", length = 100)
    private String kpi_360_relatedEntity;

    @Column(name = "kpi_360_related_entity_id")
    private Long kpi_360_relatedEntityId;

    public enum NotifType {
        KPI_UPDATE, LEAVE_APPROVAL, PERFORMANCE_REVIEW, SYSTEM_ALERT, GENERAL
    }

    public enum Priority {
        LOW, MEDIUM, HIGH
    }

	public Long getKpi_360_notifId() {
		return kpi_360_notifId;
	}

	public void setKpi_360_notifId(Long kpi_360_notifId) {
		this.kpi_360_notifId = kpi_360_notifId;
	}

	public Employee getKpi_360_employee() {
		return kpi_360_employee;
	}

	public void setKpi_360_employee(Employee kpi_360_employee) {
		this.kpi_360_employee = kpi_360_employee;
	}

	public String getKpi_360_message() {
		return kpi_360_message;
	}

	public void setKpi_360_message(String kpi_360_message) {
		this.kpi_360_message = kpi_360_message;
	}

	public NotifType getKpi_360_notifType() {
		return kpi_360_notifType;
	}

	public void setKpi_360_notifType(NotifType kpi_360_notifType) {
		this.kpi_360_notifType = kpi_360_notifType;
	}

	public LocalDateTime getKpi_360_createdOn() {
		return kpi_360_createdOn;
	}

	public void setKpi_360_createdOn(LocalDateTime kpi_360_createdOn) {
		this.kpi_360_createdOn = kpi_360_createdOn;
	}

	public boolean isKpi_360_isRead() {
		return kpi_360_isRead;
	}

	public void setKpi_360_isRead(boolean kpi_360_isRead) {
		this.kpi_360_isRead = kpi_360_isRead;
	}

	public Priority getKpi_360_priority() {
		return kpi_360_priority;
	}

	public void setKpi_360_priority(Priority kpi_360_priority) {
		this.kpi_360_priority = kpi_360_priority;
	}

	public LocalDateTime getKpi_360_expiresOn() {
		return kpi_360_expiresOn;
	}

	public void setKpi_360_expiresOn(LocalDateTime kpi_360_expiresOn) {
		this.kpi_360_expiresOn = kpi_360_expiresOn;
	}

	public String getKpi_360_relatedEntity() {
		return kpi_360_relatedEntity;
	}

	public void setKpi_360_relatedEntity(String kpi_360_relatedEntity) {
		this.kpi_360_relatedEntity = kpi_360_relatedEntity;
	}

	public Long getKpi_360_relatedEntityId() {
		return kpi_360_relatedEntityId;
	}

	public void setKpi_360_relatedEntityId(Long kpi_360_relatedEntityId) {
		this.kpi_360_relatedEntityId = kpi_360_relatedEntityId;
	}

	@Override
	public String toString() {
		return "Notification [kpi_360_notifId=" + kpi_360_notifId + ", kpi_360_employee=" + kpi_360_employee
				+ ", kpi_360_message=" + kpi_360_message + ", kpi_360_notifType=" + kpi_360_notifType
				+ ", kpi_360_createdOn=" + kpi_360_createdOn + ", kpi_360_isRead=" + kpi_360_isRead
				+ ", kpi_360_priority=" + kpi_360_priority + ", kpi_360_expiresOn=" + kpi_360_expiresOn
				+ ", kpi_360_relatedEntity=" + kpi_360_relatedEntity + ", kpi_360_relatedEntityId="
				+ kpi_360_relatedEntityId + "]";
	}

	public Notification(Long kpi_360_notifId, Employee kpi_360_employee, String kpi_360_message,
			NotifType kpi_360_notifType, LocalDateTime kpi_360_createdOn, boolean kpi_360_isRead,
			Priority kpi_360_priority, LocalDateTime kpi_360_expiresOn, String kpi_360_relatedEntity,
			Long kpi_360_relatedEntityId) {
		super();
		this.kpi_360_notifId = kpi_360_notifId;
		this.kpi_360_employee = kpi_360_employee;
		this.kpi_360_message = kpi_360_message;
		this.kpi_360_notifType = kpi_360_notifType;
		this.kpi_360_createdOn = kpi_360_createdOn;
		this.kpi_360_isRead = kpi_360_isRead;
		this.kpi_360_priority = kpi_360_priority;
		this.kpi_360_expiresOn = kpi_360_expiresOn;
		this.kpi_360_relatedEntity = kpi_360_relatedEntity;
		this.kpi_360_relatedEntityId = kpi_360_relatedEntityId;
	}

	public Notification() {
		super();
		// TODO Auto-generated constructor stub
	}
    
    
}