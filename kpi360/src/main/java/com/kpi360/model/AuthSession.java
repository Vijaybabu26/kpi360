package com.kpi360.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auth_session")
public class AuthSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kpi_360_session_id")
    private Long authsessionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kpi_360_emp_id", nullable = false)
    private Employee authemployee;

    @Column(name = "kpi_360_token", nullable = false, unique = true, length = 255)
    private String authtoken;

    @Column(name = "kpi_360_device_info", length = 255)
    private String authdeviceInfo;

    @Column(name = "kpi_360_ip_address", length = 45)
    private String authipAddress;

    @Column(name = "kpi_360_created_on", nullable = false, updatable = false)
    private LocalDateTime authcreatedOn = LocalDateTime.now();

    @Column(name = "kpi_360_expires_on")
    private LocalDateTime authexpiresOn;

    @Column(name = "kpi_360_is_active", nullable = false)
    private boolean authisActive = true;

    @Column(name = "kpi_360_token_type", nullable = false, length = 20)
    private String authtokenType; // "ACCESS" or "REFRESH"

    @Column(name = "kpi_360_last_accessed")
    private LocalDateTime authlastAccessed;

    public AuthSession() {}

	public Long getAuthsessionId() {
		return authsessionId;
	}

	public void setAuthsessionId(Long authsessionId) {
		this.authsessionId = authsessionId;
	}

	public Employee getAuthemployee() {
		return authemployee;
	}

	public void setAuthemployee(Employee authemployee) {
		this.authemployee = authemployee;
	}

	public String getAuthtoken() {
		return authtoken;
	}

	public void setAuthtoken(String authtoken) {
		this.authtoken = authtoken;
	}

	public String getAuthdeviceInfo() {
		return authdeviceInfo;
	}

	public void setAuthdeviceInfo(String authdeviceInfo) {
		this.authdeviceInfo = authdeviceInfo;
	}

	public String getAuthipAddress() {
		return authipAddress;
	}

	public void setAuthipAddress(String authipAddress) {
		this.authipAddress = authipAddress;
	}

	public LocalDateTime getAuthcreatedOn() {
		return authcreatedOn;
	}

	public void setAuthcreatedOn(LocalDateTime authcreatedOn) {
		this.authcreatedOn = authcreatedOn;
	}

	public LocalDateTime getAuthexpiresOn() {
		return authexpiresOn;
	}

	public void setAuthexpiresOn(LocalDateTime authexpiresOn) {
		this.authexpiresOn = authexpiresOn;
	}

	public boolean isAuthisActive() {
		return authisActive;
	}

	public void setAuthisActive(boolean authisActive) {
		this.authisActive = authisActive;
	}

	public String getAuthtokenType() {
		return authtokenType;
	}

	public void setAuthtokenType(String authtokenType) {
		this.authtokenType = authtokenType;
	}

	public LocalDateTime getAuthlastAccessed() {
		return authlastAccessed;
	}

	public void setAuthlastAccessed(LocalDateTime authlastAccessed) {
		this.authlastAccessed = authlastAccessed;
	}

	@Override
	public String toString() {
		return "AuthSession [authsessionId=" + authsessionId + ", authemployee=" + authemployee + ", authtoken="
				+ authtoken + ", authdeviceInfo=" + authdeviceInfo + ", authipAddress=" + authipAddress
				+ ", authcreatedOn=" + authcreatedOn + ", authexpiresOn=" + authexpiresOn + ", authisActive="
				+ authisActive + ", authtokenType=" + authtokenType + ", authlastAccessed=" + authlastAccessed + "]";
	}

	public AuthSession(Long authsessionId, Employee authemployee, String authtoken, String authdeviceInfo,
			String authipAddress, LocalDateTime authcreatedOn, LocalDateTime authexpiresOn, boolean authisActive,
			String authtokenType, LocalDateTime authlastAccessed) {
		super();
		this.authsessionId = authsessionId;
		this.authemployee = authemployee;
		this.authtoken = authtoken;
		this.authdeviceInfo = authdeviceInfo;
		this.authipAddress = authipAddress;
		this.authcreatedOn = authcreatedOn;
		this.authexpiresOn = authexpiresOn;
		this.authisActive = authisActive;
		this.authtokenType = authtokenType;
		this.authlastAccessed = authlastAccessed;
	}

    
}