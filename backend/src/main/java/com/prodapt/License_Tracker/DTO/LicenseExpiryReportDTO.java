package com.prodapt.License_Tracker.DTO;
import java.time.LocalDate;
public class LicenseExpiryReportDTO {
  private String licenseId;
  private String softwareName;
  private LocalDate validTo;
  private long daysRemaining;
  public String getLicenseId() {
	return licenseId;
  }
  public void setLicenseId(String licenseId) {
	this.licenseId = licenseId;
  }
  public String getSoftwareName() {
	return softwareName;
  }
  public void setSoftwareName(String softwareName) {
	this.softwareName = softwareName;
  }
  public LocalDate getValidTo() {
	return validTo;
  }
  public void setValidTo(LocalDate validTo) {
	this.validTo = validTo;
  }
  public long getDaysRemaining() {
	return daysRemaining;
  }
  public void setDaysRemaining(long daysRemaining) {
	this.daysRemaining = daysRemaining;
  }
    }
