package com.kpi360.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "employee_skill")
public class EmployeeSkill {

    @EmbeddedId
    private EmployeeSkillId kpi_360_id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("empskillempId") // field inside EmployeeSkillId
    @JoinColumn(name = "kpi_360_emp_id", nullable = false)
    private Employee empskillemployee;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("empskillskillId") // field inside EmployeeSkillId
    @JoinColumn(name = "kpi_360_skill_id", nullable = false)
    private Skill empskillskill;

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_360_proficiency", nullable = false)
    private Proficiency empskillproficiency;

    @Column(name = "kpi_360_certified", nullable = false)
    private boolean empskillcertified = false;

    @Column(name = "kpi_360_certified_on")
    private LocalDate empskillcertifiedOn;

    // ==============================
    // Enum
    // ==============================
    public enum Proficiency {
        BEGINNER, INTERMEDIATE, EXPERT
    }

    // ==============================
    // Composite Key
    // ==============================
    @Embeddable
    public static class EmployeeSkillId implements Serializable {
        @Column(name = "kpi_360_emp_id")
        private Long empskillempId;

        @Column(name = "kpi_360_skill_id")
        private Long empskillskillId;

        public EmployeeSkillId() {}

        public EmployeeSkillId(Long empskillempId, Long empskillskillId) {
            this.empskillempId = empskillempId;
            this.empskillskillId = empskillskillId;
        }

        public Long getEmpskillempId() { return empskillempId; }
        public void setEmpskillempId(Long empskillempId) { this.empskillempId = empskillempId; }

        public Long getEmpskillskillId() { return empskillskillId; }
        public void setEmpskillskillId(Long empskillskillId) { this.empskillskillId = empskillskillId; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof EmployeeSkillId that)) return false;
            return Objects.equals(empskillempId, that.empskillempId) &&
                   Objects.equals(empskillskillId, that.empskillskillId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(empskillempId, empskillskillId);
        }
    }

	public EmployeeSkillId getKpi_360_id() {
		return kpi_360_id;
	}

	public void setKpi_360_id(EmployeeSkillId kpi_360_id) {
		this.kpi_360_id = kpi_360_id;
	}

	public Employee getEmpskillemployee() {
		return empskillemployee;
	}

	public void setEmpskillemployee(Employee empskillemployee) {
		this.empskillemployee = empskillemployee;
	}

	public Skill getEmpskillskill() {
		return empskillskill;
	}

	public void setEmpskillskill(Skill empskillskill) {
		this.empskillskill = empskillskill;
	}

	public Proficiency getEmpskillproficiency() {
		return empskillproficiency;
	}

	public void setEmpskillproficiency(Proficiency empskillproficiency) {
		this.empskillproficiency = empskillproficiency;
	}

	public boolean isEmpskillcertified() {
		return empskillcertified;
	}

	public void setEmpskillcertified(boolean empskillcertified) {
		this.empskillcertified = empskillcertified;
	}

	public LocalDate getEmpskillcertifiedOn() {
		return empskillcertifiedOn;
	}

	public void setEmpskillcertifiedOn(LocalDate empskillcertifiedOn) {
		this.empskillcertifiedOn = empskillcertifiedOn;
	}

	@Override
	public String toString() {
		return "EmployeeSkill [kpi_360_id=" + kpi_360_id + ", empskillemployee=" + empskillemployee + ", empskillskill="
				+ empskillskill + ", empskillproficiency=" + empskillproficiency + ", empskillcertified="
				+ empskillcertified + ", empskillcertifiedOn=" + empskillcertifiedOn + "]";
	}

	public EmployeeSkill(EmployeeSkillId kpi_360_id, Employee empskillemployee, Skill empskillskill,
			Proficiency empskillproficiency, boolean empskillcertified, LocalDate empskillcertifiedOn) {
		super();
		this.kpi_360_id = kpi_360_id;
		this.empskillemployee = empskillemployee;
		this.empskillskill = empskillskill;
		this.empskillproficiency = empskillproficiency;
		this.empskillcertified = empskillcertified;
		this.empskillcertifiedOn = empskillcertifiedOn;
	}

	public EmployeeSkill() {
		super();
		// TODO Auto-generated constructor stub
	}

    
}
