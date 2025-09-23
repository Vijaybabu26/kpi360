package com.kpi360.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDateTime;

public class LeaveBalanceDTO {
    private Long leaveBalanceId;

    @NotNull(message = "Leave type ID is required")
    private Long leaveTypeId;

    @NotNull(message = "Balance is required")
    @PositiveOrZero(message = "Balance must be non-negative")
    private Double balance;

    private Double accrued;
    private Double used;

    @NotNull(message = "Year is required")
    private Integer year;

    private Long employeeId;
    private LocalDateTime lastUpdated;

    // Constructors
    public LeaveBalanceDTO() {}

    public LeaveBalanceDTO(Long leaveBalanceId, Long leaveTypeId, Double balance, Double accrued, Double used,
                          Integer year, Long employeeId, LocalDateTime lastUpdated) {
        this.leaveBalanceId = leaveBalanceId;
        this.leaveTypeId = leaveTypeId;
        this.balance = balance;
        this.accrued = accrued;
        this.used = used;
        this.year = year;
        this.employeeId = employeeId;
        this.lastUpdated = lastUpdated;
    }

    // Getters and setters
    public Long getLeaveBalanceId() {
        return leaveBalanceId;
    }

    public void setLeaveBalanceId(Long leaveBalanceId) {
        this.leaveBalanceId = leaveBalanceId;
    }

    public Long getLeaveTypeId() {
        return leaveTypeId;
    }

    public void setLeaveTypeId(Long leaveTypeId) {
        this.leaveTypeId = leaveTypeId;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public Double getAccrued() {
        return accrued;
    }

    public void setAccrued(Double accrued) {
        this.accrued = accrued;
    }

    public Double getUsed() {
        return used;
    }

    public void setUsed(Double used) {
        this.used = used;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}