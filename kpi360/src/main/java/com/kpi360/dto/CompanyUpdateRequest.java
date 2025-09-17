package com.kpi360.dto;

public class CompanyUpdateRequest {
    private String companyName;
    private String companyDomain;
    private String companyindustry;
    private Boolean companyisActive;
    private String companytimezone;
    private String companycountry;
    private String companysubscriptionPlan;

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getCompanyDomain() { return companyDomain; }
    public void setCompanyDomain(String companyDomain) { this.companyDomain = companyDomain; }
    public String getCompanyindustry() { return companyindustry; }
    public void setCompanyindustry(String companyindustry) { this.companyindustry = companyindustry; }
    public Boolean getCompanyisActive() { return companyisActive; }
    public void setCompanyisActive(Boolean companyisActive) { this.companyisActive = companyisActive; }
    public String getCompanytimezone() { return companytimezone; }
    public void setCompanytimezone(String companytimezone) { this.companytimezone = companytimezone; }
    public String getCompanycountry() { return companycountry; }
    public void setCompanycountry(String companycountry) { this.companycountry = companycountry; }
    public String getCompanysubscriptionPlan() { return companysubscriptionPlan; }
    public void setCompanysubscriptionPlan(String companysubscriptionPlan) { this.companysubscriptionPlan = companysubscriptionPlan; }
}
