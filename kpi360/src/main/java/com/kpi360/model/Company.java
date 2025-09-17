package com.kpi360.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Arrays;

@Entity
@Table(name = "company")
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_comp_id")
    private Long companyId;

    @Column(name = "kpi_360_comp_name", nullable = false, unique = true, length = 200)
    private String companyName;

    @Column(name = "kpi_360_comp_domain", unique = true, length = 150)
    private String companyDomain;

    @Column(name = "kpi_360_industry", length = 100)
    private String companyindustry;

    @Column(name = "kpi_360_comp_logo")
    private String companyLogo;

    @Column(name = "kpi_360_is_active", nullable = false)
    private boolean companyisActive = true;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime companycreatedOn = LocalDateTime.now();

    @Column(name = "kpi_360_updated_on")
    private LocalDateTime companyupdatedOn = LocalDateTime.now();

    @Column(name = "kpi_360_timezone", length = 50)
    private String companytimezone = "UTC";

    @Column(name = "kpi_360_country", length = 100)
    private String companycountry;

    @Enumerated(EnumType.STRING)
    @Column(name = "kpi_360_subscription_plan", nullable = false)
    private SubscriptionPlan companysubscriptionPlan = SubscriptionPlan.FREE;

    public enum SubscriptionPlan {
        FREE, STANDARD, PREMIUM
    }

	public Long getCompanyId() {
		return companyId;
	}

	public void setCompanyId(Long companyId) {
		this.companyId = companyId;
	}

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getCompanyDomain() {
		return companyDomain;
	}

	public void setCompanyDomain(String companyDomain) {
		this.companyDomain = companyDomain;
	}

	public String getCompanyindustry() {
		return companyindustry;
	}

	public void setCompanyindustry(String companyindustry) {
		this.companyindustry = companyindustry;
	}


	
	
	

	public boolean isCompanyisActive() {
		return companyisActive;
	}
//
	public String getCompanyLogo() {
		return companyLogo;
	}

	public void setCompanyLogo(String companyLogo) {
		this.companyLogo = companyLogo;
	}

	public void setCompanyisActive(boolean companyisActive) {
		this.companyisActive = companyisActive;
	}

	public LocalDateTime getCompanycreatedOn() {
		return companycreatedOn;
	}

	public void setCompanycreatedOn(LocalDateTime companycreatedOn) {
		this.companycreatedOn = companycreatedOn;
	}

	public LocalDateTime getCompanyupdatedOn() {
		return companyupdatedOn;
	}

	public void setCompanyupdatedOn(LocalDateTime companyupdatedOn) {
		this.companyupdatedOn = companyupdatedOn;
	}

	public String getCompanytimezone() {
		return companytimezone;
	}

	public void setCompanytimezone(String companytimezone) {
		this.companytimezone = companytimezone;
	}

	public String getCompanycountry() {
		return companycountry;
	}

	public void setCompanycountry(String companycountry) {
		this.companycountry = companycountry;
	}

	public SubscriptionPlan getCompanysubscriptionPlan() {
		return companysubscriptionPlan;
	}

	public void setCompanysubscriptionPlan(SubscriptionPlan companysubscriptionPlan) {
		this.companysubscriptionPlan = companysubscriptionPlan;
	}

	

	@Override
	public String toString() {
		return "Company [companyId=" + companyId + ", companyName=" + companyName + ", companyDomain=" + companyDomain
				+ ", companyindustry=" + companyindustry + ", companyLogo=" + companyLogo + ", companyisActive="
				+ companyisActive + ", companycreatedOn=" + companycreatedOn + ", companyupdatedOn=" + companyupdatedOn
				+ ", companytimezone=" + companytimezone + ", companycountry=" + companycountry
				+ ", companysubscriptionPlan=" + companysubscriptionPlan + "]";
	}

	public Company(Long companyId, String companyName, String companyDomain, String companyindustry, String companyLogo,
			boolean companyisActive, LocalDateTime companycreatedOn, LocalDateTime companyupdatedOn,
			String companytimezone, String companycountry, SubscriptionPlan companysubscriptionPlan) {
		super();
		this.companyId = companyId;
		this.companyName = companyName;
		this.companyDomain = companyDomain;
		this.companyindustry = companyindustry;
		this.companyLogo = companyLogo;
		this.companyisActive = companyisActive;
		this.companycreatedOn = companycreatedOn;
		this.companyupdatedOn = companyupdatedOn;
		this.companytimezone = companytimezone;
		this.companycountry = companycountry;
		this.companysubscriptionPlan = companysubscriptionPlan;
	}

	public Company() {
		super();
		// TODO Auto-generated constructor stub
	}
    
    

   
}