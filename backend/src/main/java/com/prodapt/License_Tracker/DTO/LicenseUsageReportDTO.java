package com.prodapt.License_Tracker.DTO;

public class LicenseUsageReportDTO {
    private String licenseId;
    private String softwareName;
    private int maxUsage;
    private int currentUsage;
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
	public int getMaxUsage() {
		return maxUsage;
	}
	public void setMaxUsage(int maxUsage) {
		this.maxUsage = maxUsage;
	}
	public int getCurrentUsage() {
		return currentUsage;
	}
	public void setCurrentUsage(int currentUsage) {
		this.currentUsage = currentUsage;
	}

}
